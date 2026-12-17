package com.salesianostriana.dam.opify.dto.realizacion;

import com.salesianostriana.dam.opify.model.Realizacion;

import java.util.List;

/** Resultado de una realización (U5). */
public record RealizacionDetalleResponse(
        RealizacionResumenResponse resumen,
        List<RespuestaUsuarioResponse> respuestas
) {
    public static RealizacionDetalleResponse of(Realizacion r) {
        return new RealizacionDetalleResponse(RealizacionResumenResponse.of(r),
                r.getRespuestas().stream().map(RespuestaUsuarioResponse::of).toList());
    }
}
