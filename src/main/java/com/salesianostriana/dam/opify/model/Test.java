package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Un test es un conjunto ordenado de preguntas.
 *
 * Grafos de entidad: en vez de poner EAGER (que carga siempre), dejamos todo LAZY
 * y cada consulta del repositorio dice qué quiere traerse con @EntityGraph.
 *  - "Test.resumen": autor (para listados paginados).
 *  - "Test.detalle": autor y preguntas con su pregunta (para la ficha).
 *
 * En la consulta paginada NO hacemos fetch de colecciones (etiquetas, preguntas):
 * Hibernate tendría que paginar en memoria. Las etiquetas de la página se cargan en
 * una segunda consulta con grafo (findConEtiquetasByIdIn) y las preguntas con
 * @BatchSize, en bloques con un IN (...).
 *
 * ¿Por qué "Test.detalle" no trae también las etiquetas? Porque hacer fetch de dos
 * colecciones a la vez genera un producto cartesiano: con 2 etiquetas y 4 preguntas
 * salen 8 filas, y la List de preguntas aparecería duplicada (puntuación máxima x2).
 * Regla práctica: como mucho UNA colección por grafo; el resto, con @BatchSize.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@NamedEntityGraph(name = "Test.resumen", attributeNodes = {
        @NamedAttributeNode("creadoPor")
})
@NamedEntityGraph(name = "Test.detalle", attributeNodes = {
        @NamedAttributeNode("creadoPor"),
        @NamedAttributeNode(value = "preguntas", subgraph = "preguntas")
}, subgraphs = {
        @NamedSubgraph(name = "preguntas", attributeNodes = @NamedAttributeNode("pregunta"))
})
public class Test extends BaseEntity {

    @Column(nullable = false)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    /** Minutos para hacerlo. null = sin límite. */
    private Integer tiempoLimiteMin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PenalizacionFallo penalizacionFallo = PenalizacionFallo.NINGUNA;

    /** Solo los tests publicados son visibles para el rol USER. */
    @Builder.Default
    private boolean publicado = false;

    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private LocalDateTime fechaActualizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creado_por_id")
    private Usuario creadoPor;

    @ManyToMany
    @JoinTable(name = "test_etiqueta",
            joinColumns = @JoinColumn(name = "test_id"),
            inverseJoinColumns = @JoinColumn(name = "etiqueta_id"))
    @BatchSize(size = 20)
    @Builder.Default
    private Set<Etiqueta> etiquetas = new HashSet<>();

    /** Composición: si se borra el test, se borran sus TestPregunta (no las preguntas del banco). */
    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    @BatchSize(size = 20)
    @Builder.Default
    private List<TestPregunta> preguntas = new ArrayList<>();

    // ---- Métodos helper: mantienen sincronizados los dos lados de la relación ----

    public void addEtiqueta(Etiqueta etiqueta) {
        etiquetas.add(etiqueta);
        etiqueta.getTests().add(this);
    }

    public void removeEtiqueta(Etiqueta etiqueta) {
        etiquetas.remove(etiqueta);
        etiqueta.getTests().remove(this);
    }

    public TestPregunta addPregunta(Pregunta pregunta, double puntuacion) {
        TestPregunta tp = TestPregunta.builder()
                .test(this)
                .pregunta(pregunta)
                .puntuacion(puntuacion)
                .orden(preguntas.size() + 1)
                .build();
        preguntas.add(tp);
        return tp;
    }

    public void removePregunta(TestPregunta tp) {
        preguntas.remove(tp);
        tp.setTest(null);
    }

    public double getPuntuacionMaxima() {
        return preguntas.stream().mapToDouble(TestPregunta::getPuntuacion).sum();
    }
}
