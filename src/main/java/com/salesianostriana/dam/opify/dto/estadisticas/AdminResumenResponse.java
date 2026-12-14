package com.salesianostriana.dam.opify.dto.estadisticas;

/** Contadores del panel de administración (A1). */
public record AdminResumenResponse(
        long totalUsuarios,
        long totalTests,
        long testsPublicados,
        long totalPreguntas,
        long totalRealizaciones
) {}
