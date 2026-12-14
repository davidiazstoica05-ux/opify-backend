package com.salesianostriana.dam.opify.model;

/**
 * Cuánto resta un fallo, como fracción del valor de la pregunta.
 * Ejemplo: con UN_TERCIO, fallar una pregunta de 1 punto resta 0,33.
 */
public enum PenalizacionFallo {
    NINGUNA(0.0),
    UN_CUARTO(0.25),
    UN_TERCIO(1.0 / 3),
    MEDIA(0.5);

    private final double factor;

    PenalizacionFallo(double factor) {
        this.factor = factor;
    }

    public double getFactor() {
        return factor;
    }
}
