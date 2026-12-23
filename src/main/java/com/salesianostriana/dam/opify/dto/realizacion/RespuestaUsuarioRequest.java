package com.salesianostriana.dam.opify.dto.realizacion;

import jakarta.validation.constraints.NotNull;

import java.util.Set;

/** Lo que el usuario marcó en una pregunta. Conjunto vacío = en blanco. */
public record RespuestaUsuarioRequest(
        @NotNull(message = "{validacion.obligatorio}") Long preguntaId,
        Set<Long> opcionIds
) {}
