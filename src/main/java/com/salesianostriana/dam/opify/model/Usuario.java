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
 * Usuario de la aplicación. Implementa UserDetails para que Spring Security
 * pueda usarlo directamente al autenticar.
 *
 * No tiene colecciones (realizaciones, favoritos...): esas relaciones se navegan
 * desde el otro lado con consultas en los repositorios. Así evitamos cargar
 * medio modelo cada vez que se lee un usuario.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Usuario extends BaseEntity implements UserDetails {

    @Column(nullable = false)
    private String nombre;

    private String apellidos;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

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

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
