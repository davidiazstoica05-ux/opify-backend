package com.salesianostriana.dam.opify.dto.estadisticas;

import java.util.List;

/** Datos para las gráficas de U8. */
public record EstadisticasResponse(
        long totalRealizaciones,
        double notaMedia,
        double mejorNota,
        long aciertosTotales,
        long fallosTotales,
        long enBlancoTotales,
        List<PuntoEvolucion> evolucion,
        List<EstadisticaEtiqueta> porEtiqueta
) {
    /** Un punto de la gráfica de línea: nota de cada realización en el tiempo. */
    public record PuntoEvolucion(java.time.LocalDateTime fecha, double nota, String testNombre) {}

    /** Una barra de la gráfica por etiqueta. */
    public record EstadisticaEtiqueta(String etiqueta, long realizaciones, double notaMedia) {}
}
