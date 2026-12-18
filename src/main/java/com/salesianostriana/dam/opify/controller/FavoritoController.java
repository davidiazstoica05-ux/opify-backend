package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.favorito.FavoritoResponse;
import com.salesianostriana.dam.opify.service.FavoritoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

    /** PUT /favoritos/{testId}: marcar (idempotente) */
    @PutMapping("/{testId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('USER')")
    public void marcar(@PathVariable Long testId) {
        favoritoService.marcar(testId);
    }

    /** DELETE /favoritos/{testId}: desmarcar (idempotente) */
    @DeleteMapping("/{testId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('USER')")
    public void desmarcar(@PathVariable Long testId) {
        favoritoService.desmarcar(testId);
    }
}
