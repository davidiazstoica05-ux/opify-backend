package com.salesianostriana.dam.opify.dto.pregunta;

import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaResponse;
import com.salesianostriana.dam.opify.dto.tema.TemaResponse;
import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.model.TipoPregunta;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Pregunta del banco con sus opciones (A6–A8). Solo ADMIN.
 * multiple se mantiene por compatibilidad con el front; tipo dice lo mismo como enum (#37).
 * vecesUsada = en cuántos tests está la pregunta.
 */
public record PreguntaResponse(
        Long id,
        String enunciado,
        String explicacion,
        TemaResponse tema,
        List<EtiquetaResponse> etiquetas,
        TipoPregunta tipo,
        boolean multiple,
        long vecesUsada,
        LocalDateTime fechaActualizacion,
        List<OpcionResponse> opciones
) {
    public static PreguntaResponse of(Pregunta p, long vecesUsada) {
        return new PreguntaResponse(p.getId(), p.getEnunciado(), p.getExplicacion(),
                TemaResponse.of(p.getTema()),
                // El Set no tiene orden: por nombre para que el JSON salga siempre igual
                p.getEtiquetas().stream()
                        .sorted(Comparator.comparing(e -> e.getNombre().toLowerCase()))
                        .map(EtiquetaResponse::of).toList(),
                p.getTipo(), p.isMultiple(), vecesUsada, p.getFechaActualizacion(),
                p.getOpciones().stream().map(OpcionResponse::of).toList());
    }
}
