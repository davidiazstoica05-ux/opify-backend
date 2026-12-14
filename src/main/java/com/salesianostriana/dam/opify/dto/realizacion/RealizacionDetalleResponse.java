package com.salesianostriana.dam.opify.dto.realizacion;

import java.util.List;

/** Resultado de una realización (U5). */
public record RealizacionDetalleResponse(
        RealizacionResumenResponse resumen,
        List<RespuestaUsuarioResponse> respuestas
) {}
