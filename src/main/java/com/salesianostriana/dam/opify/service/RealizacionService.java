package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.realizacion.FinalizarRealizacionRequest;
import com.salesianostriana.dam.opify.dto.realizacion.RealizacionDetalleResponse;
import com.salesianostriana.dam.opify.dto.realizacion.RealizacionEnCursoResponse;
import com.salesianostriana.dam.opify.dto.realizacion.RespuestaUsuarioRequest;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.*;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RealizacionService {

    private final RealizacionRepository realizacionRepository;
    private final TestRepository testRepository;
    private final UsuarioActual usuarioActual;

    /** Empieza un test. Si no está publicado, 404 como si no existiera. */
    @Transactional
    public RealizacionEnCursoResponse iniciar(Long testId) {
        Test test = testRepository.findById(testId)
                .filter(Test::isPublicado)
                .orElseThrow(() -> new EntidadNoEncontradaException("test", testId));
        Realizacion r = Realizacion.builder().usuario(usuarioActual.get()).test(test).build();
        return RealizacionEnCursoResponse.of(realizacionRepository.save(r));
    }

    /** Corrige y cierra. Solo el dueño; 409 si ya estaba finalizada. */
    @Transactional
    public RealizacionDetalleResponse finalizar(Long id, FinalizarRealizacionRequest request) {
        Realizacion r = buscar(id, false);
        if (r.getEstado() == EstadoRealizacion.FINALIZADA)
            throw new ConflictoException("La realización ya está finalizada");

        // De la lista del body a preguntaId -> opciones marcadas (null = en blanco)
        Map<Long, Set<Long>> marcadas = new HashMap<>();
        for (RespuestaUsuarioRequest ru : request.respuestas())
            if (ru.opcionIds() != null) marcadas.put(ru.preguntaId(), ru.opcionIds());

        r.finalizar(marcadas);
        return RealizacionDetalleResponse.of(r);
    }

    /** Ver la corrección: el dueño o un ADMIN. */
    @Transactional(readOnly = true)
    public RealizacionDetalleResponse findById(Long id) {
        return RealizacionDetalleResponse.of(buscar(id, true));
    }

    /** Si no es del usuario actual (ni ADMIN cuando se permite), 404: no desvelamos que existe. */
    private Realizacion buscar(Long id, boolean adminPuede) {
        Realizacion r = realizacionRepository.findById(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("realización", id));
        Usuario yo = usuarioActual.get();
        boolean esMia = r.getUsuario().getId().equals(yo.getId());
        boolean esAdmin = adminPuede && yo.getRol() == Rol.ADMIN;
        if (!esMia && !esAdmin)
            throw new EntidadNoEncontradaException("realización", id);
        return r;
    }
}
