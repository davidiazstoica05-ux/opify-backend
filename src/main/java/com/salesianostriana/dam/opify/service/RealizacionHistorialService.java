package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.realizacion.RealizacionResumenResponse;
import com.salesianostriana.dam.opify.error.AccesoProhibidoException;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Realizacion;
import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

/**
 * HU-07: historial de realizaciones (consultar y borrar).
 *
 * Está separado del service de "realizar un test" (HU-06) a propósito: así cada HU
 * tiene sus propios ficheros y no nos pisamos al hacer merge.
 */
@Service
@RequiredArgsConstructor
public class RealizacionHistorialService {

    private final RealizacionRepository realizacionRepository;
    private final UsuarioActual usuarioActual;

    /** U6: realizaciones del usuario actual. El orden (más recientes primero) lo marca el controller. */
    @Transactional(readOnly = true)
    public PageResponse<RealizacionResumenResponse> findMias(Pageable pageable) {
        Usuario yo = usuarioActual.get();
        return PageResponse.of(
                realizacionRepository.findByUsuarioId(yo.getId(), pageable),
                RealizacionResumenResponse::of);
    }

    /** A12: realizaciones de todos los usuarios. Los dos filtros son opcionales (null = sin filtrar). */
    @Transactional(readOnly = true)
    public PageResponse<RealizacionResumenResponse> findAllAdmin(Long usuarioId, Long testId, Pageable pageable) {
        return PageResponse.of(buscar(usuarioId, testId, pageable), RealizacionResumenResponse::of);
    }
    /**
     * U7 y A13: borra una realización. Puede hacerlo su dueño o un ADMIN.
     *
     * @throws EntidadNoEncontradaException (404) si no existe
     * @throws AccesoProhibidoException     (403) si es de otro usuario y quien pregunta no es ADMIN
     */
    @Transactional
    public void borrar(Long id) {
        Realizacion realizacion = realizacionRepository.findById(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("realización", id));

        Usuario yo = usuarioActual.get();
        boolean esAdmin = yo.getRol() == Rol.ADMIN;
        boolean esDueno = realizacion.getUsuario().getId().equals(yo.getId());

        if (!esAdmin && !esDueno) {
            // 403 con el texto en messages.properties: lo resuelve GlobalExceptionHandler
            throw new AccesoProhibidoException("error.realizacion.borrar-ajena");
        }
        realizacionRepository.delete(realizacion);
    }

    private Page<Realizacion> buscar(Long usuarioId, Long testId, Pageable pageable) {
        if (usuarioId != null && testId != null) {
            return realizacionRepository.findByUsuarioIdAndTestId(usuarioId, testId, pageable);
        }
        if (usuarioId != null) {
            return realizacionRepository.findByUsuarioId(usuarioId, pageable);
        }
        if (testId != null) {
            return realizacionRepository.findByTestId(testId, pageable);
        }
        return realizacionRepository.findAllBy(pageable);
    }
}