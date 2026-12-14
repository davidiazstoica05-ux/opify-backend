package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * Entidad intermedia Usuario-Test. Podría ser un @ManyToMany en Usuario,
 * pero necesitamos la fecha en la que se añadió (para ordenar "Mis favoritos"),
 * así que la modelamos como entidad. Un usuario no puede marcar dos veces el mismo test.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "test_id"}))
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Favorito extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_id")
    private Test test;

    @Builder.Default
    private LocalDateTime fechaAnadido = LocalDateTime.now();
}
