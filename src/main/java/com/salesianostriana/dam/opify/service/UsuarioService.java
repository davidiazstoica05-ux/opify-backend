package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioRequest;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.FavoritoRepository;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestión de usuarios por el ADMIN (A14–A17). */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RealizacionRepository realizacionRepository;
    private final FavoritoRepository favoritoRepository;
    private final TestRepository testRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioActual usuarioActual;

    /** A14: listado con búsqueda (sin distinguir mayúsculas ni tildes) y filtro por rol. */
    @Transactional(readOnly = true)
    public PageResponse<UsuarioResponse> findAll(String q, Rol rol, Pageable pageable) {
        String texto = q == null ? "" : q.strip();
        return PageResponse.of(usuarioRepository.buscar(texto, rol, pageable), UsuarioResponse::of);
    }

    /** A15 */
    @Transactional(readOnly = true)
    public UsuarioResponse findById(Long id) {
        return UsuarioResponse.of(buscar(id));
    }

        /**
     * A16 (crear). La contraseña es obligatoria al crear y se guarda cifrada.
     * @throws ConflictoException (409) si el username o el email ya existen
     */
    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new PeticionIncorrectaException("La contraseña es obligatoria al crear un usuario");
        }
        String username = request.username().strip();
        String email = request.email().strip();
        if (usuarioRepository.existsByUsername(username)) {
            throw new ConflictoException("Ya existe un usuario con ese nombre de usuario");
        }
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe un usuario con ese email");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.nombre().strip())
                .apellidos(limpiar(request.apellidos()))
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .rol(request.rol())
                .activo(request.activo())
                .build();
        return UsuarioResponse.of(usuarioRepository.save(usuario));
    }

    /**
     * A16 (editar). Sin password (null o vacía) no se cambia.
     * Un admin no puede quitarse a sí mismo el rol ADMIN ni desactivarse: se quedaría fuera.
     */
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscar(id);
        boolean esUnoMismo = usuario.getId().equals(usuarioActual.get().getId());
        if (esUnoMismo && (request.rol() != Rol.ADMIN || !request.activo())) {
            throw new ConflictoException("No puedes quitarte el rol de administrador ni desactivar tu propia cuenta");
        }

        String username = request.username().strip();
        String email = request.email().strip();
        if (usuarioRepository.existsByUsernameAndIdNot(username, id)) {
            throw new ConflictoException("Ya existe un usuario con ese nombre de usuario");
        }
        if (usuarioRepository.existsByEmailAndIdNot(email, id)) {
            throw new ConflictoException("Ya existe un usuario con ese email");
        }

        usuario.setNombre(request.nombre().strip());
        usuario.setApellidos(limpiar(request.apellidos()));
        usuario.setUsername(username);
        usuario.setEmail(email);
        usuario.setRol(request.rol());
        usuario.setActivo(request.activo());
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        // Entidad gestionada: los cambios se guardan solos al terminar la transacción
        return UsuarioResponse.of(usuario);
    }

    /**
     * A17. Reglas:
     *  - Un admin no puede borrarse a sí mismo (409).
     *  - Si tiene realizaciones, 409: se perderían su historial y las estadísticas.
     *    Para quitarle el acceso, desactivarlo (activo = false) con el PUT.
     *  - Si no, se borran sus favoritos y los tests que creó se quedan sin autor.
     */
    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        if (usuario.getId().equals(usuarioActual.get().getId())) {
            throw new ConflictoException("Un administrador no puede borrarse a sí mismo");
        }
        if (realizacionRepository.existsByUsuarioId(id)) {
            throw new ConflictoException("El usuario tiene realizaciones: desactívalo en vez de borrarlo");
        }
        favoritoRepository.deleteByUsuarioId(id);
        testRepository.quitarAutor(id);
        usuarioRepository.delete(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("usuario", id));
    }

    /** "  " o null -> null; si no, sin espacios al principio ni al final. */
    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }

}