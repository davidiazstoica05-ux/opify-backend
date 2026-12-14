package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/** Una de las opciones de una pregunta. Puede haber varias correctas. */
@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Respuesta extends BaseEntity {

    @Column(nullable = false, length = 500)
    private String texto;

    private boolean correcta;

    /** Posición dentro de la pregunta (1 = A, 2 = B...). */
    private int orden;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id")
    private Pregunta pregunta;
}
