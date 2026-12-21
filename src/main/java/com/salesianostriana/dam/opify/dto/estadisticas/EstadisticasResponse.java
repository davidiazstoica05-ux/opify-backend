package com.salesianostriana.dam.opify.dto.estadisticas;

import com.salesianostriana.dam.opify.dto.test.TestResumenResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Datos del panel de inicio (U1) y de la pantalla de estadísticas (U8).
 *
 * "Ventana" = las realizaciones que se tienen en cuenta: las de los últimos N días (dias=30) o
 * las N últimas finalizadas (ultimas=10). Todo se calcula sobre la ventana, salvo
 * realizacionesEsteMes y testsPendientes, que no dependen de ella.
 */
public record EstadisticasResponse(
        /** Realizaciones FINALIZADAS de la ventana. */
        long totalRealizaciones,
        /** Realizaciones EN_CURSO de la ventana (con ultimas siempre es 0). */
        long realizacionesEnCurso,
        /** Realizaciones empezadas en el mes natural actual (de cualquier estado). */
        long realizacionesEsteMes,
        double notaMedia,
        /** Nota media del periodo anterior de la misma duración. null con ultimas o si no hay datos. */
        Double notaMediaAnterior,
        double mejorNota,
        /** Nombre del test de la mejor nota. null si no hay realizaciones. */
        String mejorNotaTest,
        long aciertosTotales,
        long fallosTotales,
        long enBlancoTotales,
        /** Duración media de las realizaciones finalizadas, en minutos (1 decimal). */
        double tiempoMedioMinutos,
        List<PuntoEvolucion> evolucion,
        List<EstadisticaEtiqueta> porEtiqueta,
        /** Los 3 tests con la nota media más baja de la ventana. */
        List<TestAReforzar> testsAReforzar,
        /** Hasta 3 tests publicados sin aprobar (última nota menor que 5) o sin hacer. */
        List<TestResumenResponse> testsPendientes
) {
    /** Un punto de la gráfica de línea: nota de cada realización en el tiempo. */
    public record PuntoEvolucion(LocalDateTime fecha, double nota, String testNombre) {}

    /** Una barra de la gráfica por etiqueta: % de preguntas acertadas en los tests con esa etiqueta. */
    public record EstadisticaEtiqueta(String etiqueta, long realizaciones, double notaMedia, double porcentajeAciertos) {}

    /** Una fila de «Tests a reforzar». */
    public record TestAReforzar(Long testId, String testNombre, long intentos, double notaMedia) {}
}
