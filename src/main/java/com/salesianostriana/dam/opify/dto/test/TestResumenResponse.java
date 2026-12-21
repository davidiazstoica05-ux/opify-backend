package com.salesianostriana.dam.opify.dto.test;

import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaResponse;
import com.salesianostriana.dam.opify.model.PenalizacionFallo;
import com.salesianostriana.dam.opify.model.Test;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Tarjeta de test en los listados (U2, A2, U11).
 * {@code favorito}: si el usuario actual lo tiene en favoritos (para el corazón).
 * {@code numRealizaciones}: cuántas veces se ha hecho (columna "Realiz." de A2).
 */
public record TestResumenResponse(
        Long id,
        String nombre,
        String descripcion,
        int numPreguntas,
        double puntuacionMaxima,
        Integer tiempoLimiteMin,
        PenalizacionFallo penalizacionFallo,
        boolean publicado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion,
        long numRealizaciones,
        List<EtiquetaResponse> etiquetas,
        boolean favorito
) {
    public static TestResumenResponse of(Test t, boolean favorito, long numRealizaciones) {
        return new TestResumenResponse(t.getId(), t.getNombre(), t.getDescripcion(),
                t.getPreguntas().size(), t.getPuntuacionMaxima(), t.getTiempoLimiteMin(),
                t.getPenalizacionFallo(), t.isPublicado(), t.getFechaCreacion(),
                t.getFechaActualizacion(), numRealizaciones,
                t.getEtiquetas().stream()
                        .sorted(Comparator.comparing(e -> e.getNombre()))
                        .map(EtiquetaResponse::of).toList(),
                favorito);
    }
}
