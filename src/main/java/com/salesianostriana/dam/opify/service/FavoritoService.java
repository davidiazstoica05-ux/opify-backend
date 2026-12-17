package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.favorito.FavoritoResponse;
import com.salesianostriana.dam.opify.repository.FavoritoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Favoritos del usuario actual (U11, y el corazón de U2/U3). */
@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final UsuarioActual usuarioActual;

    /** U11: mis favoritos. El mapeo a DTO va dentro de la transacción (open-in-view=false). */
    @Transactional(readOnly = true)
    public PageResponse<FavoritoResponse> findMios(Pageable pageable) {
        Long usuarioId = usuarioActual.get().getId();
        return PageResponse.of(favoritoRepository.findByUsuarioId(usuarioId, pageable), FavoritoResponse::of);
    }
}
