package com.salesianostriana.dam.opify.dto.etiqueta;

import com.salesianostriana.dam.opify.model.ColorEtiqueta;
import com.salesianostriana.dam.opify.model.Etiqueta;

public record EtiquetaResponse(
        Long id,
        String nombre,
        ColorEtiqueta color
) {
    public static EtiquetaResponse of(Etiqueta e) {
        return new EtiquetaResponse(e.getId(), e.getNombre(), e.getColor());
    }
}
