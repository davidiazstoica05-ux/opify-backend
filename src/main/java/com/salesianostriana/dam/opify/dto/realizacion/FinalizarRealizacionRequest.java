package com.salesianostriana.dam.opify.dto.realizacion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record FinalizarRealizacionRequest(
        @NotNull(message = "{validacion.obligatorio}") List<@Valid RespuestaUsuarioRequest> respuestas
) {}
