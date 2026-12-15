package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * Usuario de la aplicación.
 *
 * No tiene colecciones (realizaciones, favoritos...): esas relaciones se navegan
 * desde el otro lado con consultas en los repositorios. Así evitamos cargar
 * medio modelo cada vez que se lee un usuario.
 *
 * TODO (issue "Registro + login + JWT"): implementar UserDetails para Spring Security.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Usuario extends BaseEntity {

    @Column(nullable = false)
    private String nombre;

    private String apellidos;

    @Column(nullable = false, unique = true)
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
}
