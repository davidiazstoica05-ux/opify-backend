package com.salesianostriana.dam.opify.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.pregunta.OpcionRequest;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaFiltro;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaRequest;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.model.Opcion;
import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.repository.EtiquetaRepository;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import com.salesianostriana.dam.opify.repository.PreguntaSpecs;
import com.salesianostriana.dam.opify.repository.RespuestaUsuarioRepository;
import com.salesianostriana.dam.opify.repository.TestPreguntaRepository;

import lombok.RequiredArgsConstructor;



@Service
@RequiredArgsConstructor
public class PreguntaService {

    /** Campos por los que se puede ordenar el banco (#37). Otro campo da 400. */
    private static final Set<String> CAMPOS_ORDEN = Set.of("fechaActualizacion", "enunciado", "vecesUsada", "tema");

    private final PreguntaRepository preguntaRepository;
    private final RespuestaUsuarioRepository respuestaUsuarioRepository;
    private final TestPreguntaRepository testPreguntaRepository;
    private final EtiquetaRepository etiquetaRepository;


    /**
     * Búsqueda avanzada del banco (#37): filtros opcionales y combinables, orden y paginación.
     * El orden lo pone la Specification (vecesUsada y tema no son columnas), así que a
     * findAll se le pasa la página SIN sort.
     */
    @Transactional(readOnly = true)
    public PageResponse<PreguntaResponse> buscar(PreguntaFiltro filtro, Pageable pageable) {
        validarFiltro(filtro);
        Sort sort = validarOrden(pageable.getSort());

        Page<Pregunta> resultado = preguntaRepository.findAll(
                PreguntaSpecs.filtrar(filtro).and(PreguntaSpecs.ordenadoPor(sort)),
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));

        // vecesUsada de toda la página en una sola consulta (las que no salen, 0 usos)
        Map<Long, Long> usos = testPreguntaRepository.usosPorPregunta(
                resultado.getContent().stream().map(Pregunta::getId).toList());
        return PageResponse.of(resultado, p -> PreguntaResponse.of(p, usos.getOrDefault(p.getId(), 0L)));
    }

    private void validarFiltro(PreguntaFiltro filtro) {
        if (filtro.desde() != null && filtro.hasta() != null && filtro.desde().isAfter(filtro.hasta())) {
            throw new PeticionIncorrectaException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
    }

    private Sort validarOrden(Sort sort) {
        for (Sort.Order o : sort) {
            if (!CAMPOS_ORDEN.contains(o.getProperty())) {
                throw new PeticionIncorrectaException("No se puede ordenar por '" + o.getProperty()
                        + "'. Campos permitidos: fechaActualizacion, enunciado, vecesUsada, tema");
            }
        }
        return sort.isSorted() ? sort : Sort.by(Sort.Direction.DESC, "fechaActualizacion");
    }

    private Pregunta buscarPorId(Long id){

        return preguntaRepository.findConOpcionesById(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("pregunta", id));

    }

    private PreguntaResponse respuesta(Pregunta pregunta) {
        return PreguntaResponse.of(pregunta, testPreguntaRepository.countByPreguntaId(pregunta.getId()));
    }

    @Transactional(readOnly = true)
    public PreguntaResponse obtenerPorId(Long id){

        return respuesta(buscarPorId(id));
    }

    @Transactional
    public PreguntaResponse crear(PreguntaRequest request) {

        validarOpciones(request);

        Pregunta pregunta = Pregunta.builder()
                .enunciado(request.enunciado())
                .explicacion(request.explicacion())
                .tema(request.tema())
                .etiquetas(buscarEtiquetas(request.etiquetaIds()))
                .build();


        for (OpcionRequest opcion : request.opciones()) {
            pregunta.addOpcion(Opcion.builder()
                    .texto(opcion.texto())
                    .correcta(opcion.correcta())
                    .build());
        }


        // saveAndFlush: @UpdateTimestamp pone la fecha al hacer el INSERT, y sin flush saldría null en la respuesta
        return respuesta(preguntaRepository.saveAndFlush(pregunta));
    }

    private void validarOpciones(PreguntaRequest request) {

        boolean hayCorrecta = request.opciones().stream().anyMatch(OpcionRequest::correcta);

        if (!hayCorrecta) {
            throw new PeticionIncorrectaException("La pregunta debe tener al menos una opción correcta");
        }
    }

    /** null o vacía = sin etiquetas. Si alguna no existe, 400 (como en TestService). */
    private Set<Etiqueta> buscarEtiquetas(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        Set<Long> distintas = new HashSet<>(ids);
        List<Etiqueta> etiquetas = etiquetaRepository.findAllById(distintas);
        if (etiquetas.size() != distintas.size()) {
            throw new PeticionIncorrectaException("Alguna de las etiquetas no existe");
        }
        return new HashSet<>(etiquetas);
    }

    @Transactional
    public PreguntaResponse actualizar(Long id, PreguntaRequest request) {
        Pregunta pregunta = buscarPorId(id);

        if (respuestaUsuarioRepository.existsByPreguntaId(id)) {
            throw new ConflictoException("No se puede editar una pregunta que ya han contestado");
        }
        validarOpciones(request);


        pregunta.setEnunciado(request.enunciado());
        pregunta.setExplicacion(request.explicacion());
        pregunta.setTema(request.tema());
        pregunta.getEtiquetas().clear();
        pregunta.getEtiquetas().addAll(buscarEtiquetas(request.etiquetaIds()));
        // Si solo cambian opciones o etiquetas, la fila de pregunta no cambia y @UpdateTimestamp
        // no saltaría: tocar la fecha fuerza el UPDATE (y Hibernate pone la hora al hacerlo)
        pregunta.setFechaActualizacion(LocalDateTime.now());


        pregunta.getOpciones().clear();
        for (OpcionRequest opcion : request.opciones()) {
            pregunta.addOpcion(Opcion.builder()
                    .texto(opcion.texto())
                    .correcta(opcion.correcta())
                    .build());
        }


        preguntaRepository.flush();

        return respuesta(pregunta);
    }

    @Transactional
    public void eliminar(Long id) {
        // Se busca primero para que un id inexistente dé 404 y no 409
        Pregunta pregunta = buscarPorId(id);

        // Se comprueba antes de borrar para devolver 409 en vez del 500 de la clave ajena
        if (testPreguntaRepository.existsByPreguntaId(id)) {
            throw new ConflictoException("No se puede borrar una pregunta que está en algún test");
        }

        if (respuestaUsuarioRepository.existsByPreguntaId(id)) {
            throw new ConflictoException("No se puede borrar una pregunta que ya han contestado");
        }

        // Las opciones se borran en cascada (CascadeType.ALL + orphanRemoval) y las filas de
        // pregunta_etiqueta las quita Hibernate al ser esta pregunta la dueña de la relación
        preguntaRepository.delete(pregunta);
    }

}
