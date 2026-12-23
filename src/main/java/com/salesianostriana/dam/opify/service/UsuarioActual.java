package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Único punto del back que sabe quién es "el usuario actual".
 *
 * Todos los services que trabajan con "lo mío" (perfil, favoritos, realizaciones,
 * estadísticas...) deben pedirlo aquí con {@code usuarioActual.get()} y nunca
 * buscarlo por su cuenta.
 *
 * Sale del token JWT: JwtAuthenticationFilter deja al usuario autenticado en el
 * SecurityContext y aquí se vuelve a leer de la BD, para devolver una entidad
 * gestionada por JPA dentro de la transacción de quien la pide.
 */
// Hecho a mano by David
@Service
@RequiredArgsConstructor
public class UsuarioActual {

    private final UsuarioRepository usuarioRepository;

    /**
     * Devuelve la entidad del usuario que hace la petición.
     * Es para uso interno de los services: los controllers devuelven DTOs, nunca la entidad.
     *
     * Solo tiene sentido en endpoints que exigen sesión iniciada.
     *
     * @throws EntidadNoEncontradaException (404) si el usuario no existe
     */
    // Parcialmente con IA by David
    public Usuario get() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new EntidadNoEncontradaException("usuario", username));
    }
}