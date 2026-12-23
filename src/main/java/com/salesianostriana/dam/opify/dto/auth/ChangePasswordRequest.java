package com.salesianostriana.dam.opify.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "{validacion.obligatorio}") String oldPassword,
        @NotBlank(message = "{validacion.obligatorio}") @Size(min = 8, max = 64, message = "{validacion.tamano.rango}") String newPassword,
        @NotBlank(message = "{validacion.obligatorio}") String verifyNewPassword
) {}
