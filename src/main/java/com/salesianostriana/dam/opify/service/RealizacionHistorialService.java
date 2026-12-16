package com.salesianostriana.dam.opify.service;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.realizacion.RealizacionResumenResponse;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;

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
}