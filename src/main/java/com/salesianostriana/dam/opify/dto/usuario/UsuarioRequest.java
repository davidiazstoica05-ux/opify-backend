package com.salesianostriana.dam.opify.dto.usuario;

import com.salesianostriana.dam.opify.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * El ADMIN crea o edita un usuario (A16).
 * Al editar, password puede ir vacío para no cambiarla y username se ignora (es el sub del JWT).
 * Por eso username y password se exigen en el service al crear, no aquí.
 */
public record UsuarioRequest(
        @NotBlank(message = "{validacion.obligatorio}") @Size(max = 60, message = "{validacion.tamano.max}") String nombre,
        @NotBlank(message = "{validacion.obligatorio}") @Size(max = 100, message = "{validacion.tamano.max}") String apellidos,
        @Size(min = 3, max = 30, message = "{validacion.tamano.rango}") String username,
        @NotBlank(message = "{validacion.obligatorio}") @Email(message = "{validacion.email}") String email,
        @Size(min = 8, max = 64, message = "{validacion.tamano.rango}") String password,
        @NotNull(message = "{validacion.obligatorio}") Rol rol,
        boolean activo
) {}
