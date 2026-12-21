package com.salesianostriana.dam.opify.model;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RealizacionTest {

    /** Pregunta de 2 opciones (ids id*10+1 e id*10+2); la correcta es la segunda. */
    private static Pregunta pregunta(long id) {
        Pregunta p = Pregunta.builder().id(id).enunciado("P" + id).build();
        p.addOpcion(Opcion.builder().id(id * 10 + 1).texto("mal").build());
        p.addOpcion(Opcion.builder().id(id * 10 + 2).texto("bien").correcta(true).build());
        return p;
    }

    /** Test va cualificado porque choca con la anotación de JUnit. */
    private static Realizacion realizacion(PenalizacionFallo penalizacion, Pregunta... preguntas) {
        var test = com.salesianostriana.dam.opify.model.Test.builder()
                .nombre("t").penalizacionFallo(penalizacion).build();
        for (Pregunta p : preguntas) test.addPregunta(p, 1);
        return Realizacion.builder().test(test).build();
    }

    @Test
    void aciertoFalloYEnBlanco() {
        Realizacion r = realizacion(PenalizacionFallo.UN_TERCIO, pregunta(1), pregunta(2), pregunta(3));

        r.finalizar(Map.of(1L, Set.of(12L), 2L, Set.of(21L))); // 1 bien, 2 mal, 3 en blanco

        assertThat(r.getAciertos()).isEqualTo(1);
        assertThat(r.getFallos()).isEqualTo(1);
        assertThat(r.getEnBlanco()).isEqualTo(1);
        assertThat(r.getNota()).isEqualTo(2.22); // (1 - 0,33) / 3 * 10
    }

    @Test
    void notaNuncaNegativa() {
        Realizacion r = realizacion(PenalizacionFallo.MEDIA, pregunta(1));

        r.finalizar(Map.of(1L, Set.of(11L)));

        assertThat(r.getPuntuacionObtenida()).isEqualTo(-0.5);
        assertThat(r.getNota()).isZero();
    }
}
