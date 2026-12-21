package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.estadisticas.AdminResumenResponse;
import com.salesianostriana.dam.opify.dto.estadisticas.AdminResumenResponse.RealizacionesDia;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;
import com.salesianostriana.dam.opify.model.EstadoRealizacion;
import com.salesianostriana.dam.opify.repository.OpcionRepository;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final int DIAS_GRAFICA = 14;
    private static final int TESTS_EN_EL_TOP = 4;

    private final UsuarioRepository usuarioRepository;
    private final TestRepository testRepository;
    private final PreguntaRepository preguntaRepository;
    private final OpcionRepository opcionRepository;
    private final RealizacionRepository realizacionRepository;

    @Transactional(readOnly = true)
    public AdminResumenResponse resumen() {
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioMes = hoy.withDayOfMonth(1).atStartOfDay();
        long totalPreguntas = preguntaRepository.count();

        return new AdminResumenResponse(
                usuarioRepository.count(),
                usuarioRepository.countByFechaAltaGreaterThanEqual(inicioMes),
                testRepository.count(),
                testRepository.countByPublicadoTrue(),
                totalPreguntas,
                mediaOpciones(totalPreguntas),
                realizacionRepository.count(),
                realizacionRepository.countByFechaInicioGreaterThanEqual(inicioMes),
                notaMedia(inicioMes),
                realizacionesPorDia(hoy),
                realizacionRepository.testsMasRealizadosDesde(inicioMes, PageRequest.of(0, TESTS_EN_EL_TOP)),
                usuarioRepository.findTop3ByOrderByFechaAltaDescIdDesc().stream()
                        .map(UsuarioResponse::of)
                        .toList());
    }

    private double mediaOpciones(long totalPreguntas) {
        return totalPreguntas == 0 ? 0 : redondear((double) opcionRepository.count() / totalPreguntas);
    }

    /** Solo las finalizadas: una en curso tiene nota 0 y bajaría la media. */
    private Double notaMedia(LocalDateTime desde) {
        Double media = realizacionRepository.notaMediaDesde(EstadoRealizacion.FINALIZADA, desde);
        return media == null ? null : redondear(media);
    }

    /** Los últimos 14 días, de más antiguo a hoy, con un 0 en los días sin actividad. */
    private List<RealizacionesDia> realizacionesPorDia(LocalDate hoy) {
        LocalDate primerDia = hoy.minusDays(DIAS_GRAFICA - 1);
        Map<LocalDate, Long> totales = realizacionRepository.contarPorDiaDesde(primerDia.atStartOfDay()).stream()
                .collect(Collectors.toMap(RealizacionesDia::fecha, RealizacionesDia::total));

        return primerDia.datesUntil(hoy.plusDays(1))
                .map(dia -> new RealizacionesDia(dia, totales.getOrDefault(dia, 0L)))
                .toList();
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }
}
