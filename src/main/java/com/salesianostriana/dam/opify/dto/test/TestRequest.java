package com.salesianostriana.dam.opify.dto.test;

import com.salesianostriana.dam.opify.model.PenalizacionFallo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.Set;

/** Crear o editar un test (A4). Las preguntas se mandan como ids del banco + puntuación. */
public record TestRequest(
        @NotBlank @Size(max = 120) String nombre,
        @Size(max = 1000) String descripcion,
        @Positive Integer tiempoLimiteMin,
        @NotNull PenalizacionFallo penalizacionFallo,
        boolean publicado,
        Set<Long> etiquetaIds,
        @NotEmpty List<@Valid TestPreguntaRequest> preguntas
) {}
