package com.salesianostriana.dam.opify.dto.usuario;

import com.salesianostriana.dam.opify.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * El ADMIN crea o edita un usuario (A16).
 * Al editar, password puede ir vacío para no cambiarla.
 */
public record UsuarioRequest(
        @NotBlank @Size(max = 60) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Size(min = 3, max = 30) String username,
        @NotBlank @Email String email,
        @Size(min = 8, max = 64) String password,
        @NotNull Rol rol,
        boolean activo
) {}
