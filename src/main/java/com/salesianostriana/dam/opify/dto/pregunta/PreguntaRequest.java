package com.salesianostriana.dam.opify.dto.pregunta;

import com.salesianostriana.dam.opify.model.Tema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Crear o editar una pregunta del banco (A8).
 * Regla de negocio a validar en el servicio (o con una anotación propia):
 * al menos 2 opciones y al menos 1 correcta.
 * #37: tema obligatorio y etiquetaIds opcional (null o vacía = sin etiquetas).
 */
public record PreguntaRequest(
        @NotBlank @Size(max = 1000) String enunciado,
        @Size(max = 2000) String explicacion,
        @NotNull Tema tema,
        List<@NotNull Long> etiquetaIds,
        // @Size no comprueba null: sin @NotNull una petición sin opciones acabaría en 500
        @NotNull @Size(min = 2) List<@NotNull @Valid OpcionRequest> opciones
) {}
