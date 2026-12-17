package com.salesianostriana.dam.opify.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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

    /** Corrige la realización con la regla de docs/API.md. */
    public void finalizar(Map<Long, Set<Long>> marcadas) {
        for (TestPregunta tp : test.getPreguntas()) {
            Pregunta p = tp.getPregunta();
            Set<Long> marcada = marcadas.getOrDefault(p.getId(), Set.of());
            Set<Long> correctas = p.getOpciones().stream()
                    .filter(Opcion::isCorrecta).map(Opcion::getId).collect(Collectors.toSet());

            double puntos = 0;
            if (marcada.isEmpty()) {
                enBlanco++;
            } else if (marcada.equals(correctas)) {
                aciertos++;
                puntos = tp.getPuntuacion();
            } else {
                fallos++;
                double penalizacion = tp.getPuntuacion() * test.getPenalizacionFallo().getFactor();
                puntos = -penalizacion; // negativo: al sumarlo, resta
            }

            puntuacionObtenida += puntos;
            addRespuesta(RespuestaUsuario.builder().pregunta(p).correcta(puntos > 0).puntos(puntos)
                    .opcionesMarcadas(p.getOpciones().stream().filter(o -> marcada.contains(o.getId()))
                            .collect(Collectors.toSet()))
                    .build());
        }
        puntuacionMaxima = test.getPuntuacionMaxima();
        nota = Math.round(Math.max(0, puntuacionObtenida) / puntuacionMaxima * 1000) / 100.0;
        estado = EstadoRealizacion.FINALIZADA;
        fechaFin = LocalDateTime.now();
    }
}
