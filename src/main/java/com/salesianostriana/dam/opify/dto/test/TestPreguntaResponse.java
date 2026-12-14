package com.salesianostriana.dam.opify.dto.test;

import com.salesianostriana.dam.opify.model.TestPregunta;

/** Una pregunta tal como aparece dentro de un test (con su orden y puntuación en ese test). */
public record TestPreguntaResponse(
        Long preguntaId,
        int orden,
        String enunciado,
        double puntuacion
) {
    public static TestPreguntaResponse of(TestPregunta tp) {
        return new TestPreguntaResponse(tp.getPregunta().getId(), tp.getOrden(),
                tp.getPregunta().getEnunciado(), tp.getPuntuacion());
    }
}
