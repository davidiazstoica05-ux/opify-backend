package com.salesianostriana.dam.opify.dto.realizacion;

import com.salesianostriana.dam.opify.model.EstadoRealizacion;
import com.salesianostriana.dam.opify.model.Realizacion;

import java.time.LocalDateTime;

/** Fila de los listados de realizaciones (U6 y A12). */
public record RealizacionResumenResponse(
        Long id,
        Long testId,
        String testNombre,
        String username,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        EstadoRealizacion estado,
        double puntuacionObtenida,
        double puntuacionMaxima,
        double nota,
        int aciertos,
        int fallos,
        int enBlanco
) {
    public static RealizacionResumenResponse of(Realizacion r) {
        return new RealizacionResumenResponse(r.getId(), r.getTest().getId(), r.getTest().getNombre(),
                r.getUsuario().getUsername(), r.getFechaInicio(), r.getFechaFin(), r.getEstado(),
                r.getPuntuacionObtenida(), r.getPuntuacionMaxima(), r.getNota(),
                r.getAciertos(), r.getFallos(), r.getEnBlanco());
    }
}
