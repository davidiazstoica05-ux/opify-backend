package com.salesianostriana.dam.opify.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Registro público: siempre crea un usuario con rol USER. */
public record RegisterRequest(
        @NotBlank(message = "{validacion.obligatorio}") @Size(max = 60, message = "{validacion.tamano.max}") String nombre,
        @NotBlank(message = "{validacion.obligatorio}") @Size(max = 100, message = "{validacion.tamano.max}") String apellidos,
        @NotBlank(message = "{validacion.obligatorio}") @Size(min = 3, max = 30, message = "{validacion.tamano.rango}") String username,
        @NotBlank(message = "{validacion.obligatorio}") @Email(message = "{validacion.email}") String email,
        @NotBlank(message = "{validacion.obligatorio}") @Size(min = 8, max = 64, message = "{validacion.tamano.rango}") String password,
        @NotBlank(message = "{validacion.obligatorio}") String verifyPassword
) {}
