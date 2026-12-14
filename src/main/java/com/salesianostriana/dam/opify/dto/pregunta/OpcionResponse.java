package com.salesianostriana.dam.opify.dto.pregunta;

import com.salesianostriana.dam.opify.model.Opcion;

/** Opción CON la marca de correcta. Solo para ADMIN o para la corrección. */
public record OpcionResponse(
        Long id,
        int orden,
        String texto,
        boolean correcta
) {
    public static OpcionResponse of(Opcion r) {
        return new OpcionResponse(r.getId(), r.getOrden(), r.getTexto(), r.isCorrecta());
    }
}
