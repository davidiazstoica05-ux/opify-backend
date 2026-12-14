package com.salesianostriana.dam.opify.dto.realizacion;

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
) {}
