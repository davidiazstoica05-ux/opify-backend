package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Entidad intermedia entre Test y Pregunta.
 *
 * No es un simple @ManyToMany porque la asociación tiene datos propios:
 * la puntuación de la pregunta DENTRO de ese test y su orden.
 * Es lo que el guion llama "puntuación dentro de un test".
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"test_id", "pregunta_id"}))
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class TestPregunta extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_id")
    private Test test;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id")
    private Pregunta pregunta;

    @Builder.Default
    private double puntuacion = 1.0;

    private int orden;
}
