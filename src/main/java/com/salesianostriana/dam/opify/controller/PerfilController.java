package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.usuario.UpdatePerfilRequest;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;
import com.salesianostriana.dam.opify.service.PerfilService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * HU-03: "mi cuenta" (U9 Mi perfil y U10 baja).
 *
 * Comparte la ruta /auth/me con AuthController (HU-02), que tiene el GET.
 * Spring lo permite porque cada controller atiende métodos HTTP distintos.
 */
@RestController
@RequestMapping("/auth/me")
@RequiredArgsConstructor
public class PerfilController {

    private final PerfilService perfilService;

    /** U9: editar mis datos. 400 si no son válidos, 409 si el email ya es de otro. */
    @PutMapping
    @PreAuthorize("isAuthenticated()")
    public UsuarioResponse actualizar(@Valid @RequestBody UpdatePerfilRequest request) {
        return perfilService.actualizar(request);
    }

    /**
     * U10: darme de baja. Solo USER: el SecurityConfig solo pide estar autenticado
     * en esta ruta, así que esta anotación es la que impide que un ADMIN se dé de baja (403).
     */
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('USER')")
    public void darDeBaja() {
        perfilService.darDeBaja();
    }
}
