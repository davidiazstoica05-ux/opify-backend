package com.salesianostriana.dam.opify.dto.realizacion;

import jakarta.validation.constraints.NotNull;

import java.util.Set;

/** Lo que el usuario marcó en una pregunta. Conjunto vacío = en blanco. */
public record RespuestaUsuarioRequest(
        @NotNull Long preguntaId,
        Set<Long> respuestaIds
) {}
