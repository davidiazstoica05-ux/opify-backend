package com.salesianostriana.dam.opify.dto.realizacion;

import com.salesianostriana.dam.opify.dto.pregunta.OpcionResponse;
import com.salesianostriana.dam.opify.model.Opcion;
import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.model.RespuestaUsuario;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Corrección de una pregunta en U5: todas las opciones (con la correcta) y lo que marcó el usuario. */
public record RespuestaUsuarioResponse(
        Long preguntaId,
        String enunciado,
        String explicacion,
        List<OpcionResponse> opciones,
        Set<Long> opcionesMarcadas,
        boolean correcta,
        double puntos
) {
    public static RespuestaUsuarioResponse of(RespuestaUsuario ru) {
        Pregunta p = ru.getPregunta();
        return new RespuestaUsuarioResponse(p.getId(), p.getEnunciado(), p.getExplicacion(),
                p.getOpciones().stream().map(OpcionResponse::of).toList(),
                ru.getOpcionesMarcadas().stream().map(Opcion::getId).collect(Collectors.toSet()),
                ru.isCorrecta(), ru.getPuntos());
    }
}
