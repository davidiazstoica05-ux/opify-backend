package com.salesianostriana.dam.opify.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.salesianostriana.dam.opify.dto.estadisticas.EstadisticasResponse;
import com.salesianostriana.dam.opify.dto.estadisticas.EstadisticasResponse.EstadisticaEtiqueta;
import com.salesianostriana.dam.opify.dto.estadisticas.EstadisticasResponse.PuntoEvolucion;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.EstadoRealizacion;
import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.model.Realizacion;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.EstadisticasRepository;

import lombok.RequiredArgsConstructor;

/**
 * HU-08: estadísticas del usuario actual para el panel de inicio (U1) y la pantalla U8.
 *
 * Solo cuentan las realizaciones FINALIZADAS: una en curso todavía no tiene nota.
 * Los datos ya vienen calculados en cada Realizacion (nota, aciertos, fallos...), así que aquí
 * solo se agrupan y se promedian las últimas N; no hace falta recorrer las respuestas.
 */
@Service
@RequiredArgsConstructor
public class EstadisticasService {

    /** Valores que ofrece el filtro de U1 y U8. */
    private static final Set<Integer> ULTIMAS_PERMITIDAS = Set.of(10, 20, 50);

    private final EstadisticasRepository estadisticasRepository;
    private final UsuarioActual usuarioActual;

    /**
     * @param ultimas cuántas realizaciones finalizadas recientes se tienen en cuenta (10, 20 o 50)
     * @throws PeticionIncorrectaException (400) si ultimas no es uno de los valores permitidos
     */
    @Transactional(readOnly = true)
    public EstadisticasResponse findMias(int ultimas) {
        if (!ULTIMAS_PERMITIDAS.contains(ultimas)) {
            throw new PeticionIncorrectaException("El parámetro ultimas debe ser 10, 20 o 50");
        }
        Usuario yo = usuarioActual.get();

        // Las N más recientes, de la más nueva a la más antigua
        List<Realizacion> recientes = new ArrayList<>(estadisticasRepository.findByUsuarioIdAndEstado(
                yo.getId(),
                EstadoRealizacion.FINALIZADA,
                PageRequest.of(0, ultimas, Sort.by(Sort.Direction.DESC, "fechaInicio"))));

        // La gráfica de evolución se dibuja de izquierda (la más antigua) a derecha (la más nueva)
        Collections.reverse(recientes);
        return calcular(recientes);
    }

    /** Recibe las realizaciones ya ordenadas de más antigua a más nueva. */
    private EstadisticasResponse calcular(List<Realizacion> realizaciones) {
        DoubleSummaryStatistics notas = new DoubleSummaryStatistics();
        long aciertos = 0;
        long fallos = 0;
        long enBlanco = 0;
        List<PuntoEvolucion> evolucion = new ArrayList<>();
        // TreeMap: las etiquetas salen siempre en orden alfabético
        Map<String, DoubleSummaryStatistics> notasPorEtiqueta = new TreeMap<>();

        for (Realizacion r : realizaciones) {
            notas.accept(r.getNota());
            aciertos += r.getAciertos();
            fallos += r.getFallos();
            enBlanco += r.getEnBlanco();
            evolucion.add(new PuntoEvolucion(r.getFechaInicio(), r.getNota(), r.getTest().getNombre()));

            // Cada realización cuenta una vez en cada etiqueta de su test
            for (Etiqueta etiqueta : r.getTest().getEtiquetas()) {
                notasPorEtiqueta
                        .computeIfAbsent(etiqueta.getNombre(), nombre -> new DoubleSummaryStatistics())
                        .accept(r.getNota());
            }
        }

        List<EstadisticaEtiqueta> porEtiqueta = new ArrayList<>();
        notasPorEtiqueta.forEach((nombre, estadisticas) ->
                porEtiqueta.add(new EstadisticaEtiqueta(nombre, estadisticas.getCount(), redondear(estadisticas.getAverage()))));

        // Sin realizaciones, DoubleSummaryStatistics daría un máximo de -Infinity: se devuelve 0
        boolean hayDatos = notas.getCount() > 0;
        return new EstadisticasResponse(
                notas.getCount(),
                hayDatos ? redondear(notas.getAverage()) : 0,
                hayDatos ? notas.getMax() : 0,
                aciertos,
                fallos,
                enBlanco,
                evolucion,
                porEtiqueta);
    }

    /** Dos decimales, para que el JSON no devuelva cosas como 6.716999999. */
    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
