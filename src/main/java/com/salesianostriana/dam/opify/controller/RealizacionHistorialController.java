package com.salesianostriana.dam.opify.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.realizacion.RealizacionResumenResponse;
import com.salesianostriana.dam.opify.service.RealizacionHistorialService;

import lombok.RequiredArgsConstructor;

/**
 * HU-07: historial de realizaciones.
 *
 * Las rutas están completas en cada método porque este controller mezcla
 * /realizaciones/... (USER) y /admin/realizaciones (ADMIN).
 * Los @PreAuthorize no hacen nada hasta que la HU-02 active la seguridad por método.
 */
@RestController
@RequiredArgsConstructor
public class RealizacionHistorialController {

    private final RealizacionHistorialService historialService;

    /** U6 · GET /realizaciones/mias?page=0&size=10 (más recientes primero por defecto) */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/realizaciones/mias")
    public PageResponse<RealizacionResumenResponse> findMias(
            @PageableDefault(size = 10, sort = "fechaInicio", direction = Sort.Direction.DESC) Pageable pageable) {
        return historialService.findMias(pageable);
    }

    /** U7 y A13 · DELETE /realizaciones/{id}: dueño o ADMIN. */
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/realizaciones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id) {
        historialService.borrar(id);
    }

    /** A12 · GET /admin/realizaciones?usuarioId=2&testId=1&page=0&size=10 (los filtros son opcionales). */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/realizaciones")
    public PageResponse<RealizacionResumenResponse> findAllAdmin(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) Long testId,
            @PageableDefault(size = 10, sort = "fechaInicio", direction = Sort.Direction.DESC) Pageable pageable) {
        return historialService.findAllAdmin(usuarioId, testId, pageable);
    }
}
