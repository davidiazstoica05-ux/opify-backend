package com.salesianostriana.dam.opify.dto.favorito;

import com.salesianostriana.dam.opify.dto.test.TestResumenResponse;
import com.salesianostriana.dam.opify.model.Favorito;

import java.time.LocalDateTime;

public record FavoritoResponse(
        TestResumenResponse test,
        LocalDateTime fechaAnadido
) {
    public static FavoritoResponse of(Favorito f, long numRealizaciones) {
        return new FavoritoResponse(TestResumenResponse.of(f.getTest(), true, numRealizaciones),
                f.getFechaAnadido());
    }
}
