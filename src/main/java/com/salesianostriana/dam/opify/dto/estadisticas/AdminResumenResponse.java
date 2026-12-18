package com.salesianostriana.dam.opify.dto.estadisticas;

import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Datos del panel de administración (A1). "Mes" es el mes natural, desde el día 1.
 * notaMediaMes es null si este mes no hay ninguna realización finalizada.
 */
public record AdminResumenResponse(
        long totalUsuarios,
        long usuariosNuevosMes,
        long totalTests,
        long testsPublicados,
        long totalPreguntas,
        double mediaOpciones,
        long totalRealizaciones,
        long realizacionesMes,
        Double notaMediaMes,
        List<RealizacionesDia> realizacionesPorDia,
        List<TestMasRealizado> testsMasRealizados,
        List<UsuarioResponse> ultimosUsuarios
) {
    /** Un punto de la gráfica de línea: realizaciones iniciadas ese día. */
    public record RealizacionesDia(LocalDate fecha, long total) {}

    /** Una fila de "Tests más realizados". */
    public record TestMasRealizado(Long testId, String nombre, long total) {}
}
