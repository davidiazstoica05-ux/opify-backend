package com.salesianostriana.dam.opify.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Registro público: siempre crea un usuario con rol USER. */
public record RegisterRequest(
        @NotBlank @Size(max = 60) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Size(min = 3, max = 30) String username,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 64) String password,
        @NotBlank String verifyPassword
) {}
