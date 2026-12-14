package com.salesianostriana.dam.opify.dto.test;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** El orden lo da la posición en la lista. */
public record TestPreguntaRequest(
        @NotNull Long preguntaId,
        @Positive double puntuacion
) {}
