package com.salesianostriana.dam.opify.dto.tema;

import com.salesianostriana.dam.opify.model.Tema;

/** Tema del temario (#37): codigo es el valor que se manda en los filtros y en PreguntaRequest. */
public record TemaResponse(
        String codigo,
        int numero,
        String nombre
) {
    public static TemaResponse of(Tema t) {
        return new TemaResponse(t.name(), t.getNumero(), t.getNombre());
    }
}
