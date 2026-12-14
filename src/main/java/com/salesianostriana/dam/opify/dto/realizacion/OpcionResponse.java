package com.salesianostriana.dam.opify.dto.realizacion;

import com.salesianostriana.dam.opify.model.Respuesta;

/** Opción de respuesta SIN la marca de correcta: es lo que ve el usuario mientras hace el test. */
public record OpcionResponse(
        Long id,
        int orden,
        String texto
) {
    public static OpcionResponse of(Respuesta r) {
        return new OpcionResponse(r.getId(), r.getOrden(), r.getTexto());
    }
}
