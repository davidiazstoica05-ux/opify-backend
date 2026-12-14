package com.salesianostriana.dam.opify.dto.realizacion;

import java.util.List;

/** Pregunta tal como se muestra en U4 (realizar test). */
public record PreguntaEnCursoResponse(
        Long preguntaId,
        int orden,
        String enunciado,
        double puntuacion,
        boolean multiple,
        List<OpcionEnCursoResponse> opciones
) {}
