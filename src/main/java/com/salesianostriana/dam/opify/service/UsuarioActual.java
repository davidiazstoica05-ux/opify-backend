package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Único punto del back que sabe quién es "el usuario actual".
 *
 * Todos los services que trabajan con "lo mío" (perfil, favoritos, realizaciones,
 * estadísticas...) deben pedirlo aquí con {@code usuarioActual.get()} y nunca
 * buscarlo por su cuenta.
 *
 * PROVISIONAL: mientras no haya login, el usuario actual es SIEMPRE "user"
 * (Pablo Opositor, rol USER) del DataSeed. En el perfil prod no existe, así que
 * los endpoints "míos" darán 404 hasta la HU-02.
 */
@Service
@RequiredArgsConstructor
public class UsuarioActual {

    // TODO HU-02: quitar esta constante y sacar el username del token con
    // SecurityContextHolder.getContext().getAuthentication().getName()
    private static final String USERNAME_PROVISIONAL = "user";

    private final UsuarioRepository usuarioRepository;

    /**
     * Devuelve la entidad del usuario que hace la petición.
     * Es para uso interno de los services: los controllers devuelven DTOs, nunca la entidad.
     *
     * @throws EntidadNoEncontradaException (404) si el usuario no existe
     */
    public Usuario get() {
        return usuarioRepository.findByUsername(USERNAME_PROVISIONAL)
                .orElseThrow(() -> new EntidadNoEncontradaException("usuario", USERNAME_PROVISIONAL));
    }
}