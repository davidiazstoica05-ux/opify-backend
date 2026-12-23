package com.salesianostriana.dam.opify.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** El USER edita su propio perfil (U9). El username y el rol no se cambian aquí. */
public record UpdatePerfilRequest(
        @NotBlank(message = "{validacion.obligatorio}") @Size(max = 60, message = "{validacion.tamano.max}") String nombre,
        @NotBlank(message = "{validacion.obligatorio}") @Size(max = 100, message = "{validacion.tamano.max}") String apellidos,
        @NotBlank(message = "{validacion.obligatorio}") @Email(message = "{validacion.email}") String email
) {}
