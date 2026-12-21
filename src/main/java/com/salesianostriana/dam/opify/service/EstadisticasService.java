package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.estadisticas.EstadisticasResponse;
import com.salesianostriana.dam.opify.dto.estadisticas.EstadisticasResponse.EstadisticaEtiqueta;
import com.salesianostriana.dam.opify.dto.estadisticas.EstadisticasResponse.PuntoEvolucion;
import com.salesianostriana.dam.opify.dto.estadisticas.EstadisticasResponse.TestAReforzar;
import com.salesianostriana.dam.opify.dto.test.TestResumenResponse;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.EstadoRealizacion;
import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.model.Realizacion;
import com.salesianostriana.dam.opify.model.Test;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.EstadisticasRepository;
import com.salesianostriana.dam.opify.repository.FavoritoRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * HU-08: estadísticas del usuario actual para el panel de inicio (U1) y la pantalla U8.
 *
 * Todo el cálculo está en {@link #calcular}, un método que no toca la base de datos (recibe las
 * realizaciones ya cargadas): así se entiende de un vistazo y se puede probar solo.
 */
@Service
@RequiredArgsConstructor
public class EstadisticasService {

    /** Valores que ofrece el filtro «Últimas 10 / 20 / 50» de U1. */
    private static final Set<Integer> ULTIMAS_PERMITIDAS = Set.of(10, 20, 50);
    /** Valores que ofrece el desplegable «Periodo» (días). */
    private static final Set<Integer> DIAS_PERMITIDOS = Set.of(7, 30, 90, 365);
    private static final int DIAS_POR_DEFECTO = 30;
    /** A partir de esta nota (sobre 10) un test cuenta como aprobado. */
    private static final double NOTA_APROBADO = 5.0;
    /** Cuántos tests salen en «Tests a reforzar» y en «Sigue practicando». */
    private static final int MAX_TESTS = 3;

    private final EstadisticasRepository estadisticasRepository;
    private final TestRepository testRepository;
    private final FavoritoRepository favoritoRepository;
    private final UsuarioActual usuarioActual;

    /**
     * @param ultimas    las N últimas realizaciones finalizadas (10, 20 o 50), o null
     * @param dias       los últimos N días (7, 30, 90 o 365), o null. Sin ultimas ni dias, 30
     * @param etiquetaId solo realizaciones de tests con esa etiqueta, o null para todas
     * @throws PeticionIncorrectaException (400) si los valores no son los permitidos o se pasan ultimas y dias a la vez
     */
    @Transactional(readOnly = true)
    public EstadisticasResponse findMias(Integer ultimas, Integer dias, Long etiquetaId) {
        validar(ultimas, dias);
        Usuario yo = usuarioActual.get();

        List<Realizacion> todas = estadisticasRepository.findByUsuarioId(yo.getId());
        List<Test> publicados = testRepository.findAll().stream().filter(Test::isPublicado).toList();
        // Favorito y nº de realizaciones de los tests publicados, en una consulta cada uno
        List<Long> ids = publicados.stream().map(Test::getId).toList();
        Set<Long> favoritos = favoritoRepository.findTestIdsFavoritos(yo.getId(), ids);
        Map<Long, Long> realizaciones = testRepository.realizacionesPorTest(ids);
        Function<Test, TestResumenResponse> aResumen = t -> TestResumenResponse.of(
                t, favoritos.contains(t.getId()), realizaciones.getOrDefault(t.getId(), 0L));
        return calcular(todas, publicados, aResumen, ultimas, dias, etiquetaId, LocalDateTime.now());
    }

    private static void validar(Integer ultimas, Integer dias) {
        if (ultimas != null && dias != null) {
            throw new PeticionIncorrectaException("Usa ultimas o dias, no los dos a la vez");
        }
        if (ultimas != null && !ULTIMAS_PERMITIDAS.contains(ultimas)) {
            throw new PeticionIncorrectaException("El parámetro ultimas debe ser 10, 20 o 50");
        }
        if (dias != null && !DIAS_PERMITIDOS.contains(dias)) {
            throw new PeticionIncorrectaException("El parámetro dias debe ser 7, 30, 90 o 365");
        }
    }

    // ---------------------------------------------------------------------------------------
    // Cálculo (sin base de datos)
    // ---------------------------------------------------------------------------------------

    /**
     * @param todas      todas las realizaciones del usuario, de cualquier estado y fecha
     * @param publicados todos los tests publicados (para «Sigue practicando»)
     * @param aResumen   cómo se convierte un test en su tarjeta (con favorito y nº de realizaciones)
     * @param ahora      el momento de la petición (se pasa de fuera para poder probarlo)
     */
    private static EstadisticasResponse calcular(List<Realizacion> todas, List<Test> publicados,
                                                 Function<Test, TestResumenResponse> aResumen,
                                                 Integer ultimas, Integer dias, Long etiquetaId,
                                                 LocalDateTime ahora) {
        // 1. Solo las de la etiqueta pedida (si hay), de la más antigua a la más nueva
        List<Realizacion> propias = todas.stream()
                .filter(r -> etiquetaId == null || tieneEtiqueta(r.getTest(), etiquetaId))
                .sorted(Comparator.comparing(Realizacion::getFechaInicio))
                .toList();

        // 2. La ventana: las N últimas finalizadas o las de los últimos N días
        List<Realizacion> ventana;
        Double notaMediaAnterior = null;
        if (ultimas != null) {
            List<Realizacion> finalizadas = propias.stream().filter(EstadisticasService::estaFinalizada).toList();
            ventana = finalizadas.subList(Math.max(0, finalizadas.size() - ultimas), finalizadas.size());
        } else {
            int dd = dias != null ? dias : DIAS_POR_DEFECTO;
            LocalDateTime desde = ahora.minusDays(dd);
            LocalDateTime desdeAnterior = desde.minusDays(dd);
            ventana = propias.stream().filter(r -> !r.getFechaInicio().isBefore(desde)).toList();

            // El periodo anterior (de la misma duración) sirve para el «+1,2 vs. mes anterior»
            DoubleSummaryStatistics anteriores = propias.stream()
                    .filter(EstadisticasService::estaFinalizada)
                    .filter(r -> !r.getFechaInicio().isBefore(desdeAnterior) && r.getFechaInicio().isBefore(desde))
                    .mapToDouble(Realizacion::getNota)
                    .summaryStatistics();
            if (anteriores.getCount() > 0) {
                notaMediaAnterior = redondear(anteriores.getAverage());
            }
        }

        long enCurso = ventana.stream().filter(r -> r.getEstado() == EstadoRealizacion.EN_CURSO).count();
        LocalDateTime inicioDeMes = ahora.toLocalDate().withDayOfMonth(1).atStartOfDay();
        long esteMes = propias.stream().filter(r -> !r.getFechaInicio().isBefore(inicioDeMes)).count();

        // 3. Todo lo demás solo cuenta las finalizadas de la ventana
        DoubleSummaryStatistics notas = new DoubleSummaryStatistics();
        DoubleSummaryStatistics minutos = new DoubleSummaryStatistics();
        long aciertos = 0;
        long fallos = 0;
        long enBlanco = 0;
        double mejorNota = 0;
        String mejorNotaTest = null;
        List<PuntoEvolucion> evolucion = new ArrayList<>();
        Map<String, Acumulado> porEtiqueta = new TreeMap<>();        // alfabético
        Map<Long, Acumulado> porTest = new LinkedHashMap<>();

        for (Realizacion r : ventana) {
            if (!estaFinalizada(r)) {
                continue;
            }
            notas.accept(r.getNota());
            aciertos += r.getAciertos();
            fallos += r.getFallos();
            enBlanco += r.getEnBlanco();
            if (r.getFechaFin() != null) {
                minutos.accept(Duration.between(r.getFechaInicio(), r.getFechaFin()).toSeconds() / 60.0);
            }
            if (mejorNotaTest == null || r.getNota() > mejorNota) {
                mejorNota = r.getNota();
                mejorNotaTest = r.getTest().getNombre();
            }
            evolucion.add(new PuntoEvolucion(r.getFechaInicio(), r.getNota(), r.getTest().getNombre()));

            porTest.computeIfAbsent(r.getTest().getId(), id -> new Acumulado(r.getTest().getNombre())).sumar(r);
            // Cada realización cuenta una vez en cada etiqueta de su test
            for (Etiqueta etiqueta : r.getTest().getEtiquetas()) {
                porEtiqueta.computeIfAbsent(etiqueta.getNombre(), Acumulado::new).sumar(r);
            }
        }

        List<EstadisticaEtiqueta> barras = new ArrayList<>();
        porEtiqueta.forEach((nombre, a) -> barras.add(new EstadisticaEtiqueta(
                nombre, a.notas.getCount(), redondear(a.notas.getAverage()), a.porcentajeAciertos())));

        List<TestAReforzar> aReforzar = new ArrayList<>();
        porTest.forEach((testId, a) -> aReforzar.add(new TestAReforzar(
                testId, a.nombre, a.notas.getCount(), redondear(a.notas.getAverage()))));
        aReforzar.sort(Comparator.comparingDouble(TestAReforzar::notaMedia).thenComparing(TestAReforzar::testNombre));

        // Sin realizaciones finalizadas, DoubleSummaryStatistics daría máximos de -Infinity: se devuelve 0
        boolean hayDatos = notas.getCount() > 0;
        return new EstadisticasResponse(
                notas.getCount(),
                enCurso,
                esteMes,
                hayDatos ? redondear(notas.getAverage()) : 0,
                notaMediaAnterior,
                hayDatos ? mejorNota : 0,
                mejorNotaTest,
                aciertos,
                fallos,
                enBlanco,
                minutos.getCount() > 0 ? Math.round(minutos.getAverage() * 10.0) / 10.0 : 0,
                evolucion,
                barras,
                aReforzar.stream().limit(MAX_TESTS).toList(),
                pendientes(todas, publicados, aResumen));
    }

    /**
     * «Sigue practicando»: tests publicados cuya última realización finalizada sacó menos de 5, o
     * que nunca se han hecho. Primero los que ya se intentaron (los de peor nota antes).
     */
    private static List<TestResumenResponse> pendientes(List<Realizacion> todas, List<Test> publicados,
                                                        Function<Test, TestResumenResponse> aResumen) {
        // Nota de la última vez que se hizo cada test (las más nuevas pisan a las más antiguas)
        Map<Long, Double> ultimaNota = new HashMap<>();
        todas.stream()
                .filter(EstadisticasService::estaFinalizada)
                .sorted(Comparator.comparing(Realizacion::getFechaInicio))
                .forEach(r -> ultimaNota.put(r.getTest().getId(), r.getNota()));

        return publicados.stream()
                .filter(t -> !ultimaNota.containsKey(t.getId()) || ultimaNota.get(t.getId()) < NOTA_APROBADO)
                .sorted(Comparator.comparing((Test t) -> !ultimaNota.containsKey(t.getId()))
                        .thenComparing(t -> ultimaNota.getOrDefault(t.getId(), 0.0))
                        .thenComparing(Test::getNombre))
                .limit(MAX_TESTS)
                .map(aResumen)
                .toList();
    }

    private static boolean estaFinalizada(Realizacion r) {
        return r.getEstado() == EstadoRealizacion.FINALIZADA;
    }

    private static boolean tieneEtiqueta(Test test, Long etiquetaId) {
        return test.getEtiquetas().stream().anyMatch(e -> e.getId().equals(etiquetaId));
    }

    /** Dos decimales, para que el JSON no devuelva cosas como 6.716999999. */
    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /** Va sumando las notas y las preguntas de un grupo de realizaciones (una etiqueta o un test). */
    private static class Acumulado {
        final String nombre;
        final DoubleSummaryStatistics notas = new DoubleSummaryStatistics();
        long aciertos;
        long preguntas;

        Acumulado(String nombre) {
            this.nombre = nombre;
        }

        void sumar(Realizacion r) {
            notas.accept(r.getNota());
            aciertos += r.getAciertos();
            preguntas += r.getAciertos() + r.getFallos() + r.getEnBlanco();
        }

        /** % de preguntas acertadas sobre las contestadas o dejadas en blanco. */
        double porcentajeAciertos() {
            return preguntas == 0 ? 0 : redondear(aciertos * 100.0 / preguntas);
        }
    }
}