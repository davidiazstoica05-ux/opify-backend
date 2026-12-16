package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.auth.ChangePasswordRequest;
import com.salesianostriana.dam.opify.dto.auth.LoginRequest;
import com.salesianostriana.dam.opify.dto.auth.LoginResponse;
import com.salesianostriana.dam.opify.dto.auth.RegisterRequest;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import com.salesianostriana.dam.opify.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    /** BCrypt no admite más de 72 bytes, y una "ñ" o una tilde ocupan 2. */
    private static final int MAX_BYTES_PASSWORD = 72;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioActual usuarioActual;

    /**
     * Registro público. El rol no viene en la petición: siempre es USER (valor por
     * defecto de la entidad), así nadie puede registrarse como ADMIN.
     */
    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {
        validarPasswordNueva(request.password(), request.verifyPassword());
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

    /**
     * Comprueba las credenciales y devuelve el token. Si fallan (o la cuenta está
     * desactivada), authenticate() lanza AuthenticationException -> 401.
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        Usuario usuario = (Usuario) autenticacion.getPrincipal();

        // Se ha cargado dentro de esta transacción: JPA guarda el cambio al terminar.
        usuario.setUltimoAcceso(LocalDateTime.now());

        return new LoginResponse(jwtService.generarToken(usuario), UsuarioResponse.of(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse yo() {
        return UsuarioResponse.of(usuarioActual.get());
    }

    /**
     * Pide la contraseña actual aunque haya token: así una sesión abierta no basta para
     * quedarse con la cuenta. Los tokens ya emitidos siguen valiendo hasta que caducan.
     */
    @Transactional
    public void cambiarPassword(ChangePasswordRequest request) {
        Usuario usuario = usuarioActual.get();
        if (!passwordEncoder.matches(request.oldPassword(), usuario.getPassword())) {
            throw new PeticionIncorrectaException("La contraseña actual no es correcta");
        }
        validarPasswordNueva(request.newPassword(), request.verifyNewPassword());
        usuario.setPassword(passwordEncoder.encode(request.newPassword()));
    }

    private void validarPasswordNueva(String password, String repetida) {
        if (!password.equals(repetida)) {
            throw new PeticionIncorrectaException("Las contraseñas no coinciden");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES_PASSWORD) {
            throw new PeticionIncorrectaException("La contraseña es demasiado larga");
        }
    }
}
