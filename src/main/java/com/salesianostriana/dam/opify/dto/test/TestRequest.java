package com.salesianostriana.dam.opify.dto.test;

import com.salesianostriana.dam.opify.model.PenalizacionFallo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.Set;

/** Crear o editar un test (A4). Las preguntas se mandan como ids del banco + puntuación. */
public record TestRequest(
        @NotBlank(message = "{validacion.obligatorio}") @Size(max = 120, message = "{validacion.tamano.max}") String nombre,
        @Size(max = 1000, message = "{validacion.tamano.max}") String descripcion,
        @Positive(message = "{validacion.positivo}") Integer tiempoLimiteMin,
        @NotNull(message = "{validacion.obligatorio}") PenalizacionFallo penalizacionFallo,
        boolean publicado,
        Set<Long> etiquetaIds,
        @NotEmpty(message = "{validacion.lista.no-vacia}") List<@Valid TestPreguntaRequest> preguntas
) {}
