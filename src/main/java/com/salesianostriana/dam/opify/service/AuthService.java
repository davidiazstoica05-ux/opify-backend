package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.auth.RegisterRequest;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Registro público. El rol no viene en la petición: siempre es USER (valor por
     * defecto de la entidad), así nadie puede registrarse como ADMIN.
     */
    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {
        if (!request.password().equals(request.verifyPassword())) {
            throw new PeticionIncorrectaException("Las contraseñas no coinciden");
        }
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new ConflictoException("Ya existe un usuario con ese nombre de usuario");
        }
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictoException("Ya existe un usuario con ese email");
        }

        Usuario usuario = usuarioRepository.save(Usuario.builder()
                .nombre(request.nombre())
                .apellidos(request.apellidos())
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .build());

        return UsuarioResponse.of(usuario);
    }
}
