package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.favorito.FavoritoResponse;
import com.salesianostriana.dam.opify.service.FavoritoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/favoritos")
@RequiredArgsConstructor
public class FavoritoController {

    private final FavoritoService favoritoService;

    /** GET /favoritos?page=0&size=10 (por defecto, el último añadido primero) */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public PageResponse<FavoritoResponse> findMios(
            @PageableDefault(size = 10, sort = "fechaAnadido", direction = Sort.Direction.DESC) Pageable pageable) {
        return favoritoService.findMios(pageable);
    }
}
