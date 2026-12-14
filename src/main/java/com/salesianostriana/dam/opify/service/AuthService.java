package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.auth.ChangePasswordRequest;
import com.salesianostriana.dam.opify.dto.auth.LoginRequest;
import com.salesianostriana.dam.opify.dto.auth.LoginResponse;
import com.salesianostriana.dam.opify.dto.auth.RegisterRequest;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.Rol;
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

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public UsuarioResponse registrar(RegisterRequest req) {
        if (!req.password().equals(req.verifyPassword())) {
            throw new PeticionIncorrectaException("Las contraseñas no coinciden");
        }
        if (usuarioRepository.existsByUsername(req.username())) {
            throw new ConflictoException("El nombre de usuario ya está en uso");
        }
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new ConflictoException("El email ya está registrado");
        }

        Usuario usuario = Usuario.builder()
                .nombre(req.nombre())
                .apellidos(req.apellidos())
                .username(req.username())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .rol(Rol.USER) // el registro público nunca crea ADMIN
                .build();

        return UsuarioResponse.of(usuarioRepository.save(usuario));
    }

    @Transactional
    public LoginResponse login(LoginRequest req) {
        // Si las credenciales no valen, lanza BadCredentialsException -> 401 en el handler.
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));

        Usuario usuario = (Usuario) auth.getPrincipal();
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepository.save(usuario);

        return new LoginResponse(jwtService.generarToken(usuario), UsuarioResponse.of(usuario));
    }

    @Transactional
    public void cambiarPassword(Usuario usuario, ChangePasswordRequest req) {
        if (!passwordEncoder.matches(req.oldPassword(), usuario.getPassword())) {
            throw new PeticionIncorrectaException("La contraseña actual no es correcta");
        }
        if (!req.newPassword().equals(req.verifyNewPassword())) {
            throw new PeticionIncorrectaException("Las contraseñas nuevas no coinciden");
        }
        usuario.setPassword(passwordEncoder.encode(req.newPassword()));
        usuarioRepository.save(usuario);
    }
}
