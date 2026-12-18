package com.salesianostriana.dam.opify.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** El USER edita su propio perfil (U9). El username y el rol no se cambian aquí. */
public record UpdatePerfilRequest(
        @NotBlank @Size(max = 60) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email String email
) {}
