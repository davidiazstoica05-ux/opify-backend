package com.salesianostriana.dam.opify.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.salesianostriana.dam.opify.dto.estadisticas.EstadisticasResponse;
import com.salesianostriana.dam.opify.service.EstadisticasService;

import lombok.RequiredArgsConstructor;

/**
 * HU-08: estadísticas del usuario actual.
 * El @PreAuthorize no hace nada hasta que la HU-02 active la seguridad por método.
 */
@RestController
@RequiredArgsConstructor
public class EstadisticasController {

    private final EstadisticasService estadisticasService;

    /** U1 y U8 · GET /estadisticas/mias?ultimas=10 (solo vale 10, 20 o 50; por defecto 10). */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/estadisticas/mias")
    public EstadisticasResponse findMias(@RequestParam(defaultValue = "10") int ultimas) {
        return estadisticasService.findMias(ultimas);
    }
}