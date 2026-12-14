package com.salesianostriana.dam.opify.dto.realizacion;

import com.salesianostriana.dam.opify.model.Opcion;

/** Opción SIN la marca de correcta: es lo que ve el usuario mientras hace el test. */
public record OpcionEnCursoResponse(
        Long id,
        int orden,
        String texto
) {
    public static OpcionEnCursoResponse of(Opcion r) {
        return new OpcionEnCursoResponse(r.getId(), r.getOrden(), r.getTexto());
    }
}
