package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Usuario de la aplicación.
 *
 * No tiene colecciones (realizaciones, favoritos...): esas relaciones se navegan
 * desde el otro lado con consultas en los repositorios. Así evitamos cargar
 * medio modelo cada vez que se lee un usuario.
 *
 * Implementa UserDetails para que Spring Security la use directamente en el login
 * y en el filtro JWT. getUsername() y getPassword() los genera Lombok (@Getter).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Usuario extends BaseEntity implements UserDetails {

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellidos;

    @Column(nullable = false, unique = true, updatable = false)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    /** Siempre cifrada con el PasswordEncoder (BCrypt). */
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Rol rol = Rol.USER;

    @Builder.Default
    private boolean activo = true;

    @Builder.Default
    private LocalDateTime fechaAlta = LocalDateTime.now();

    private LocalDateTime ultimoAcceso;

    /** Spring compara los roles con el prefijo ROLE_: hasRole("ADMIN") busca "ROLE_ADMIN". */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    /** Un usuario dado de baja (activo = false) no puede iniciar sesión ni usar su token. */
    @Override
    public boolean isEnabled() {
        return activo;
    }
}
