package com.salesianostriana.dam.opify.dto.realizacion;

import com.salesianostriana.dam.opify.dto.pregunta.RespuestaResponse;

import java.util.List;
import java.util.Set;

/** Corrección de una pregunta en U5: todas las opciones (con la correcta) y lo que marcó el usuario. */
public record RespuestaUsuarioResponse(
        Long preguntaId,
        String enunciado,
        String explicacion,
        List<RespuestaResponse> opciones,
        Set<Long> respuestasMarcadas,
        boolean correcta,
        double puntos
) {}
