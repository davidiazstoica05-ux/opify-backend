package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Un usuario hace un test. Una vez finalizada NO se edita (solo se consulta o se borra).
 * Los resultados (nota, aciertos...) se guardan al finalizar para no tener que
 * recalcularlos en cada listado o en las estadísticas.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@NamedEntityGraph(name = "Realizacion.resumen", attributeNodes = {
        @NamedAttributeNode("test"),
        @NamedAttributeNode("usuario")
})
public class Realizacion extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_id")
    private Test test;

    @Builder.Default
    private LocalDateTime fechaInicio = LocalDateTime.now();

    private LocalDateTime fechaFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EstadoRealizacion estado = EstadoRealizacion.EN_CURSO;

    private double puntuacionObtenida;

    private double puntuacionMaxima;

    /** Nota sobre 10. */
    private double nota;

    private int aciertos;
    private int fallos;
    private int enBlanco;

    @OneToMany(mappedBy = "realizacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RespuestaUsuario> respuestas = new ArrayList<>();

    public void addRespuesta(RespuestaUsuario respuesta) {
        respuesta.setRealizacion(this);
        respuestas.add(respuesta);
    }
}
