package com.salesianostriana.dam.opify.dto.test;

import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaResponse;
import com.salesianostriana.dam.opify.model.PenalizacionFallo;
import com.salesianostriana.dam.opify.model.Test;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** Tarjeta de test en los listados (U2, A2, U11). */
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
        List<EtiquetaResponse> etiquetas
) {
    public static TestResumenResponse of(Test t) {
        return new TestResumenResponse(t.getId(), t.getNombre(), t.getDescripcion(),
                t.getPreguntas().size(), t.getPuntuacionMaxima(), t.getTiempoLimiteMin(),
                t.getPenalizacionFallo(), t.isPublicado(), t.getFechaCreacion(),
                t.getEtiquetas().stream()
                        .sorted(Comparator.comparing(e -> e.getNombre()))
                        .map(EtiquetaResponse::of).toList());
    }
}
