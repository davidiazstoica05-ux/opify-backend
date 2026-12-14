package com.salesianostriana.dam.opify.dto.pregunta;

import com.salesianostriana.dam.opify.model.Respuesta;

/** Opción de respuesta CON la marca de correcta. Solo para ADMIN o para la corrección. */
public record RespuestaResponse(
        Long id,
        int orden,
        String texto,
        boolean correcta
) {
    public static RespuestaResponse of(Respuesta r) {
        return new RespuestaResponse(r.getId(), r.getOrden(), r.getTexto(), r.isCorrecta());
    }
}
