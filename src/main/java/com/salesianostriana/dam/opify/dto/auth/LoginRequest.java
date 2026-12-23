package com.salesianostriana.dam.opify.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "{validacion.obligatorio}") String username,
        @NotBlank(message = "{validacion.obligatorio}") String password
) {}
