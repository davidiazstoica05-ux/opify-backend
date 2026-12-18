package com.salesianostriana.dam.opify.dto.realizacion;

import com.salesianostriana.dam.opify.model.Realizacion;
import com.salesianostriana.dam.opify.model.Test;

import java.time.LocalDateTime;
import java.util.List;

/** Respuesta de la API al empezar un test (U4). */
public record RealizacionEnCursoResponse(
        Long id,
        Long testId,
        String testNombre,
        LocalDateTime fechaInicio,
        Integer tiempoLimiteMin,
        List<PreguntaEnCursoResponse> preguntas
) {
    public static RealizacionEnCursoResponse of(Realizacion r) {
        Test t = r.getTest();
        return new RealizacionEnCursoResponse(r.getId(), t.getId(), t.getNombre(), r.getFechaInicio(),
                t.getTiempoLimiteMin(), t.getPreguntas().stream().map(PreguntaEnCursoResponse::of).toList());
    }
}
