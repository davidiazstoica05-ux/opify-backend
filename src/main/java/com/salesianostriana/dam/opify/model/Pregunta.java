package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pregunta del banco. Es reutilizable: la misma pregunta puede estar en varios
 * tests, por eso la puntuación NO está aquí sino en TestPregunta.
 *
 * #37: tema, etiquetas y fecha de actualización para la búsqueda avanzada del banco.
 * Los índices son los de los filtros y el orden más usados (tema y fecha).
 */
@Entity
@Table(indexes = {
        @Index(name = "idx_pregunta_tema", columnList = "tema"),
        @Index(name = "idx_pregunta_fecha_actualizacion", columnList = "fecha_actualizacion")
})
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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Tema tema;

    /** La pone Hibernate al insertar y en cada update: no se asigna a mano. */
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    @BatchSize(size = 50)
    @Builder.Default
    private List<Opcion> opciones = new ArrayList<>();

    /**
     * Unidireccional: a la etiqueta no le hace falta saber en qué preguntas está.
     * El índice de etiqueta_id es para el filtro por etiquetas (la PK empieza por pregunta_id).
     */
    @ManyToMany
    @JoinTable(name = "pregunta_etiqueta",
            joinColumns = @JoinColumn(name = "pregunta_id"),
            inverseJoinColumns = @JoinColumn(name = "etiqueta_id"),
            indexes = @Index(name = "idx_pregunta_etiqueta_etiqueta", columnList = "etiqueta_id"))
    @BatchSize(size = 50)
    @Builder.Default
    private Set<Etiqueta> etiquetas = new HashSet<>();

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

    public TipoPregunta getTipo() {
        return isMultiple() ? TipoPregunta.MULTIPLE : TipoPregunta.UNICA;
    }
}
