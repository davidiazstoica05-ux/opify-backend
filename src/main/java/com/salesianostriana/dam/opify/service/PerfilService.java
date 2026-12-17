package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.usuario.UpdatePerfilRequest;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * HU-03: el usuario gestiona su propia cuenta (U9 y U10).
 * Ver y cambiar la contraseña ya lo hace AuthService (HU-02): aquí no se duplica.
 */
@Service
@RequiredArgsConstructor
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioActual usuarioActual;

    /**
     * Cambia nombre, apellidos y email del usuario del token.
     * El username y el rol no se tocan aquí (UpdatePerfilRequest ni los trae).
     *
     * @throws ConflictoException (409) si el email ya lo usa otro usuario
     */
    @Transactional
    public UsuarioResponse actualizar(UpdatePerfilRequest request) {
        Usuario usuario = usuarioActual.get();

        // Quitamos espacios al principio y al final ("  Pablo  " -> "Pablo"). No hay null:
        // @NotBlank en el DTO ya lo ha rechazado con un 400 antes de llegar aquí.
        String nombre = request.nombre().strip();
        String email = request.email().strip();
        // Apellidos es opcional: si llega null, vacío o con solo espacios, se guarda null.
        String apellidos = request.apellidos() == null || request.apellidos().isBlank()
                ? null : request.apellidos().strip();

        // Se comprueba con el email ya limpio, que es el que se va a guardar.
        if (usuarioRepository.existsByEmailAndIdNot(email, usuario.getId())) {
            throw new ConflictoException("Ya existe un usuario con ese email");
        }

        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setEmail(email);

        // No hace falta save(): la entidad está gestionada por JPA dentro de esta
        // transacción y los cambios se guardan solos al terminar.
        return UsuarioResponse.of(usuario);
    }

    /**
     * U10: baja de la cuenta como soft delete (activo = false). No se borra la fila,
     * así se conservan sus realizaciones y estadísticas.
     *
     * Usuario.isEnabled() devuelve activo, así que desde ese momento el login da 401
     * y el JwtAuthenticationFilter rechaza los tokens que ya tuviera.
     * El username y el email siguen ocupados (son unique).
     */
    @Transactional
    public void darDeBaja() {
        usuarioActual.get().setActivo(false);
    }
}
