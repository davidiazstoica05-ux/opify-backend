package com.salesianostriana.dam.opify.dto.pregunta;

import com.salesianostriana.dam.opify.model.Pregunta;

import java.util.List;

/** Pregunta del banco con sus respuestas (A6–A8). Solo ADMIN. */
public record PreguntaResponse(
        Long id,
        String enunciado,
        String explicacion,
        boolean multiple,
        List<RespuestaResponse> respuestas
) {
    public static PreguntaResponse of(Pregunta p) {
        return new PreguntaResponse(p.getId(), p.getEnunciado(), p.getExplicacion(), p.isMultiple(),
                p.getRespuestas().stream().map(RespuestaResponse::of).toList());
    }
}
