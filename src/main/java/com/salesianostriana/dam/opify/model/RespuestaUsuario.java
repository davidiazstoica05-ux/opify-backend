package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;

/**
 * Lo que ha contestado el usuario a UNA pregunta dentro de una realización.
 * Sirve para pintar la corrección (U5). Si respuestasMarcadas está vacío,
 * la pregunta se dejó en blanco.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class RespuestaUsuario extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "realizacion_id")
    private Realizacion realizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id")
    private Pregunta pregunta;

    @ManyToMany
    @JoinTable(name = "respuesta_usuario_marcada",
            joinColumns = @JoinColumn(name = "respuesta_usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "respuesta_id"))
    @Builder.Default
    private Set<Respuesta> respuestasMarcadas = new HashSet<>();

    private boolean correcta;

    /** Puntos que suma (positivo) o resta por penalización (negativo). */
    private double puntos;
}
