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
@NamedEntityGraph(name = "Pregunta.conOpciones", attributeNodes = @NamedAttributeNode("opciones"))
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
    private List<Opcion> opciones = new ArrayList<>();

    public void addOpcion(Opcion opcion) {
        opcion.setPregunta(this);
        opcion.setOrden(opciones.size() + 1);
        opciones.add(opcion);
    }

    public void removeOpcion(Opcion opcion) {
        opciones.remove(opcion);
        opcion.setPregunta(null);
    }

    /** No se guarda: se deduce del nº de opciones correctas. */
    public boolean isMultiple() {
        return opciones.stream().filter(Opcion::isCorrecta).count() > 1;
    }
}
