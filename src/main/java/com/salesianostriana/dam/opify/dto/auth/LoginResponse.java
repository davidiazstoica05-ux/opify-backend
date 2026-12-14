package com.salesianostriana.dam.opify.dto.auth;

import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;

/** Lo que devuelve el login: el token y los datos básicos del usuario (incluido su rol). */
public record LoginResponse(
        String token,
        UsuarioResponse usuario
) {}
