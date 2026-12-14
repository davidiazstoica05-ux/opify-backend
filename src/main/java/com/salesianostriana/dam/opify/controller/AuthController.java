package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.auth.ChangePasswordRequest;
import com.salesianostriana.dam.opify.dto.auth.LoginRequest;
import com.salesianostriana.dam.opify.dto.auth.LoginResponse;
import com.salesianostriana.dam.opify.dto.auth.RegisterRequest;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.registrar(req);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    /** @AuthenticationPrincipal nos da el Usuario que metió el JwtAuthenticationFilter. */
    @GetMapping("/me")
    public UsuarioResponse me(@AuthenticationPrincipal Usuario usuario) {
        return UsuarioResponse.of(usuario);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPassword(@AuthenticationPrincipal Usuario usuario,
                                @Valid @RequestBody ChangePasswordRequest req) {
        authService.cambiarPassword(usuario, req);
    }
}
