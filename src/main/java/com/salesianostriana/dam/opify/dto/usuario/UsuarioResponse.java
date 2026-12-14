package com.salesianostriana.dam.opify.dto.usuario;

import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Usuario;

import java.time.LocalDateTime;

/** Nunca incluye la contraseña. */
public record UsuarioResponse(
        Long id,
        String nombre,
        String apellidos,
        String username,
        String email,
        Rol rol,
        boolean activo,
        LocalDateTime fechaAlta,
        LocalDateTime ultimoAcceso
) {
    public static UsuarioResponse of(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getApellidos(), u.getUsername(),
                u.getEmail(), u.getRol(), u.isActivo(), u.getFechaAlta(), u.getUltimoAcceso());
    }
}
