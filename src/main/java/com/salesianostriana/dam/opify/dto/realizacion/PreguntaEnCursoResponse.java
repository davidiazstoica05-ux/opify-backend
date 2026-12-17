package com.salesianostriana.dam.opify.dto.realizacion;

import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.model.TestPregunta;

import java.util.List;

/** Pregunta tal como se muestra en U4 (realizar test). */
public record PreguntaEnCursoResponse(
        Long preguntaId,
        int orden,
        String enunciado,
        double puntuacion,
        boolean multiple,
        List<OpcionEnCursoResponse> opciones
) {
    public static PreguntaEnCursoResponse of(TestPregunta tp) {
        Pregunta p = tp.getPregunta();
        return new PreguntaEnCursoResponse(p.getId(), tp.getOrden(), p.getEnunciado(), tp.getPuntuacion(),
                p.isMultiple(), p.getOpciones().stream().map(OpcionEnCursoResponse::of).toList());
    }
}
