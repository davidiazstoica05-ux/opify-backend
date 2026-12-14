package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

/**
 * Pregunta del banco. Es reutilizable: la misma pregunta puede estar en varios
 * tests, por eso la puntuación NO está aquí sino en TestPregunta.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@NamedEntityGraph(name = "Pregunta.conRespuestas", attributeNodes = @NamedAttributeNode("respuestas"))
public class Pregunta extends BaseEntity {

    @Column(nullable = false, length = 1000)
    private String enunciado;

    /** Se muestra al usuario en la corrección. */
    @Column(length = 2000)
    private String explicacion;

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    @BatchSize(size = 50)
    @Builder.Default
    private List<Respuesta> respuestas = new ArrayList<>();

    public void addRespuesta(Respuesta respuesta) {
        respuesta.setPregunta(this);
        respuesta.setOrden(respuestas.size() + 1);
        respuestas.add(respuesta);
    }

    public void removeRespuesta(Respuesta respuesta) {
        respuestas.remove(respuesta);
        respuesta.setPregunta(null);
    }

    /** No se guarda: se deduce del nº de respuestas correctas. */
    public boolean isMultiple() {
        return respuestas.stream().filter(Respuesta::isCorrecta).count() > 1;
    }
}
