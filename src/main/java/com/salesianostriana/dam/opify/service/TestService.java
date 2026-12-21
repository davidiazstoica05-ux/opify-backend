package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.test.TestDetalleResponse;
import com.salesianostriana.dam.opify.dto.test.TestPreguntaRequest;
import com.salesianostriana.dam.opify.dto.test.TestRequest;
import com.salesianostriana.dam.opify.dto.test.TestResumenResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Tamano;
import com.salesianostriana.dam.opify.model.Test;
import com.salesianostriana.dam.opify.model.TestPregunta;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.EtiquetaRepository;
import com.salesianostriana.dam.opify.repository.FavoritoRepository;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Ojo: tenemos spring.jpa.open-in-view=false. Eso significa que las colecciones
 * LAZY solo se pueden recorrer DENTRO de un método @Transactional. Por eso el
 * mapeo a DTO se hace aquí, en el servicio, y no en el controlador.
 */
@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;
    private final FavoritoRepository favoritoRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PreguntaRepository preguntaRepository;
    private final RealizacionRepository realizacionRepository;
    private final UsuarioActual usuarioActual;

    @Transactional(readOnly = true)
    public PageResponse<TestResumenResponse> findAll(String q, Long etiquetaId, Boolean publicado,
                                                     Tamano tamano, Pageable pageable) {
        Usuario usuario = usuarioActual.get();
        String texto = q == null ? "" : q.trim();
        // El filtro de estado es del ADMIN (A2); un USER solo ve los publicados, pida lo que pida
        Boolean estado = esAdmin(usuario) ? publicado : Boolean.TRUE;
        // Sin tamaño, min y max van a null y la consulta no filtra por número de preguntas
        Integer min = tamano == null ? null : tamano.getMinPreguntas();
        Integer max = tamano == null ? null : tamano.getMaxPreguntas();
        Page<Test> pagina = testRepository.buscar(texto, etiquetaId, estado, min, max, pageable);
        List<Long> ids = pagina.map(Test::getId).getContent();
        // Inicializa las etiquetas de esas mismas entidades (misma transacción): sin N+1
        testRepository.findConEtiquetasByIdIn(ids);
        // Los favoritos de la página en una consulta, no una por tarjeta
        Set<Long> favoritos = favoritoRepository.findTestIdsFavoritos(usuario.getId(), ids);
        Map<Long, Long> realizaciones = testRepository.realizacionesPorTest(ids);
        return PageResponse.of(pagina, t -> TestResumenResponse.of(t, favoritos.contains(t.getId()),
                realizaciones.getOrDefault(t.getId(), 0L)));
    }

    @Transactional(readOnly = true)
    public TestDetalleResponse findById(Long id) {
        Usuario usuario = usuarioActual.get();
        boolean admin = esAdmin(usuario);
        boolean favorito = favoritoRepository.existsByUsuarioIdAndTestId(usuario.getId(), id);
        return testRepository.findDetalleById(id)
                // 404 y no 403: un USER no debe saber que el borrador existe
                .filter(t -> admin || t.isPublicado())
                .map(t -> TestDetalleResponse.of(t, favorito))
                .orElseThrow(() -> new EntidadNoEncontradaException("test", id));
    }

    /** A4: crear. El autor es el ADMIN que lo crea. */
    @Transactional
    public TestDetalleResponse crear(TestRequest request) {
        Test test = Test.builder().creadoPor(usuarioActual.get()).build();
        aplicar(test, request);
        // favorito = false: los favoritos son de USER y esto solo lo usa un ADMIN
        return TestDetalleResponse.of(testRepository.save(test), false);
    }

    /**
     * A4: editar. Si el test ya se ha hecho alguna vez, solo se pueden cambiar los datos
     * que no afectan a la corrección (nombre, descripción, etiquetas y publicado):
     * cambiar preguntas, puntuaciones, penalización o tiempo da 409, porque dejaría
     * las notas ya guardadas sin sentido.
     */
    @Transactional
    public TestDetalleResponse actualizar(Long id, TestRequest request) {
        Test test = testRepository.findDetalleById(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("test", id));
        if (cambiaCorreccion(test, request) && realizacionRepository.existsByTestId(id)) {
            throw new ConflictoException(
                    "El test ya se ha realizado: solo se puede cambiar el nombre, la descripción, las etiquetas y si está publicado");
        }
        aplicar(test, request);
        test.setFechaActualizacion(LocalDateTime.now());
        return TestDetalleResponse.of(test, false);
    }

    /**
     * A5: borrar. Si alguien lo ha hecho, 409: se perdería su historial y sus notas
     * (para que deje de verse, basta con despublicarlo). Si no, se borran sus favoritos,
     * sus preguntas dentro del test y sus etiquetas; las preguntas del banco se quedan.
     */
    @Transactional
    public void eliminar(Long id) {
        // Se busca primero para que un id inexistente dé 404 y no 409
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("test", id));
        if (realizacionRepository.existsByTestId(id)) {
            throw new ConflictoException("No se puede borrar un test que ya se ha realizado: despublícalo");
        }
        favoritoRepository.deleteByTestId(id);
        testRepository.delete(test);
    }

    /** Vuelca el request en la entidad, validando lo que no pueden comprobar las anotaciones. */
    private void aplicar(Test test, TestRequest request) {
        test.setNombre(request.nombre().trim());
        test.setDescripcion(request.descripcion());
        test.setTiempoLimiteMin(request.tiempoLimiteMin());
        test.setPenalizacionFallo(request.penalizacionFallo());
        test.setPublicado(request.publicado());
        aplicarEtiquetas(test, request.etiquetaIds() == null ? Set.of() : request.etiquetaIds());
        aplicarPreguntas(test, request.preguntas());
    }

    /** Test es el dueño del N:M, así que basta con cambiar su Set. 400 si algún id no existe. */
    private void aplicarEtiquetas(Test test, Set<Long> etiquetaIds) {
        List<Etiqueta> etiquetas = etiquetaRepository.findAllById(etiquetaIds);
        if (etiquetas.size() != etiquetaIds.size()) {
            throw new PeticionIncorrectaException("Alguna de las etiquetas no existe");
        }
        test.getEtiquetas().clear();
        test.getEtiquetas().addAll(etiquetas);
    }

    /**
     * El orden es la posición en la lista. Las preguntas que ya estaban se reutilizan
     * (solo cambian puntuación y orden): si se borraran y se volvieran a crear, Hibernate
     * insertaría antes de borrar y saltaría la restricción única (test, pregunta).
     */
    private void aplicarPreguntas(Test test, List<TestPreguntaRequest> peticion) {
        List<Long> ids = peticion.stream().map(TestPreguntaRequest::preguntaId).toList();
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new PeticionIncorrectaException("Una pregunta no puede estar dos veces en el mismo test");
        }
        Map<Long, Pregunta> delBanco = preguntaRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Pregunta::getId, p -> p));
        if (delBanco.size() != ids.size()) {
            throw new PeticionIncorrectaException("Alguna de las preguntas no existe en el banco");
        }

        Map<Long, TestPregunta> actuales = test.getPreguntas().stream()
                .collect(Collectors.toMap(tp -> tp.getPregunta().getId(), tp -> tp));
        // Fuera las que ya no vienen
        actuales.values().stream()
                .filter(tp -> !delBanco.containsKey(tp.getPregunta().getId()))
                .toList()
                .forEach(test::removePregunta);

        List<TestPregunta> ordenadas = new ArrayList<>();
        for (TestPreguntaRequest p : peticion) {
            TestPregunta tp = actuales.get(p.preguntaId());
            if (tp == null) {
                tp = test.addPregunta(delBanco.get(p.preguntaId()), p.puntuacion());
            }
            tp.setPuntuacion(p.puntuacion());
            tp.setOrden(ordenadas.size() + 1);
            ordenadas.add(tp);
        }
        // Deja la lista en el orden pedido (es la misma colección que gestiona Hibernate)
        test.getPreguntas().clear();
        test.getPreguntas().addAll(ordenadas);
    }

    /** ¿Cambia algo que afecta a la nota? Preguntas (y su orden), puntuaciones, penalización o tiempo. */
    private boolean cambiaCorreccion(Test test, TestRequest request) {
        List<String> antes = test.getPreguntas().stream()
                .map(tp -> tp.getPregunta().getId() + ":" + tp.getPuntuacion())
                .toList();
        List<String> despues = request.preguntas().stream()
                .map(p -> p.preguntaId() + ":" + p.puntuacion())
                .toList();
        return !antes.equals(despues)
                || test.getPenalizacionFallo() != request.penalizacionFallo()
                || !Objects.equals(test.getTiempoLimiteMin(), request.tiempoLimiteMin());
    }

    private boolean esAdmin(Usuario usuario) {
        return usuario.getRol() == Rol.ADMIN;
    }
}
