package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Etiqueta extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ColorEtiqueta color = ColorEtiqueta.GRIS;

    /** Lado inverso del N:M. El dueño de la relación es Test.etiquetas. */
    @ManyToMany(mappedBy = "etiquetas")
    @Builder.Default
    private Set<Test> tests = new HashSet<>();
}
