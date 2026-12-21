package com.salesianostriana.dam.opify.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Tema del temario al que pertenece una pregunta del banco (#37).
 * Es un enum y no una entidad porque el temario es fijo: no lo edita el ADMIN.
 * Se guarda por nombre (TEMA_1...), pero se ordena por número: si se ordenara por
 * el nombre, TEMA_10 saldría antes que TEMA_2.
 */
@Getter
@RequiredArgsConstructor
public enum Tema {
    TEMA_1(1, "La Constitución Española de 1978"),
    TEMA_2(2, "Organización territorial del Estado. Las comunidades autónomas"),
    TEMA_3(3, "El Estatuto de Autonomía para Andalucía"),
    TEMA_4(4, "Organización institucional de la Comunidad Autónoma de Andalucía"),
    TEMA_5(5, "La Administración de la Junta de Andalucía"),
    TEMA_6(6, "La Unión Europea"),
    TEMA_7(7, "El Derecho Administrativo y sus fuentes"),
    TEMA_8(8, "El procedimiento administrativo común"),
    TEMA_9(9, "El personal al servicio de la Junta de Andalucía"),
    TEMA_10(10, "Igualdad de género y prevención de la violencia de género");

    private final int numero;
    private final String nombre;
}
