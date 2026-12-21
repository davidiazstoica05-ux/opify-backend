package com.salesianostriana.dam.opify.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Tamaño de un test según su número de preguntas (filtro del catálogo U2).
 * Cada tamaño guarda su rango: así la consulta solo comprueba "entre mínimo y máximo".
 */
@Getter
@RequiredArgsConstructor
public enum Tamano {
    CORTO(0, 10),
    MEDIO(11, 20),
    LARGO(21, Integer.MAX_VALUE);

    private final int minPreguntas;
    private final int maxPreguntas;
}
