package com.salesianostriana.dam.opify.dto.test;

import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaResponse;
import com.salesianostriana.dam.opify.model.PenalizacionFallo;
import com.salesianostriana.dam.opify.model.Test;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Ficha del test (U3, A3). Las preguntas van SIN opciones: para hacerlo
 * se pide la realización, y así nadie ve las correctas desde la ficha.
 * {@code favorito}: si el usuario actual lo tiene en favoritos (corazón de U3).
 */
public record TestDetalleResponse(
        Long id,
        String nombre,
        String descripcion,
        Integer tiempoLimiteMin,
        PenalizacionFallo penalizacionFallo,
        boolean publicado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion,
        String creadoPor,
        double puntuacionMaxima,
        List<EtiquetaResponse> etiquetas,
        List<TestPreguntaResponse> preguntas,
        boolean favorito
) {
    public static TestDetalleResponse of(Test t, boolean favorito) {
        return new TestDetalleResponse(t.getId(), t.getNombre(), t.getDescripcion(),
                t.getTiempoLimiteMin(), t.getPenalizacionFallo(), t.isPublicado(),
                t.getFechaCreacion(), t.getFechaActualizacion(),
                t.getCreadoPor() != null ? t.getCreadoPor().getUsername() : null,
                t.getPuntuacionMaxima(),
                t.getEtiquetas().stream()
                        .sorted(Comparator.comparing(e -> e.getNombre()))
                        .map(EtiquetaResponse::of).toList(),
                t.getPreguntas().stream().map(TestPreguntaResponse::of).toList(),
                favorito);
    }
}
