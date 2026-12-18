package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.estadisticas.EstadisticasResponse;
import com.salesianostriana.dam.opify.service.EstadisticasService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * HU-08: estadísticas del usuario actual (panel de inicio U1 y pantalla U8).
 */
@RestController
@RequiredArgsConstructor
public class EstadisticasController {

    private final EstadisticasService estadisticasService;

    /**
     * GET /estadisticas/mias
     *
     * Ventana de datos (se elige una; sin ninguna, dias=30):
     *   ?dias=30      los últimos 7, 30, 90 o 365 días
     *   ?ultimas=10   las 10, 20 o 50 últimas realizaciones finalizadas
     * Filtro opcional: ?etiquetaId=3 (solo tests con esa etiqueta).
     */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/estadisticas/mias")
    public EstadisticasResponse findMias(
            @RequestParam(required = false) Integer ultimas,
            @RequestParam(required = false) Integer dias,
            @RequestParam(required = false) Long etiquetaId) {
        return estadisticasService.findMias(ultimas, dias, etiquetaId);
    }
}