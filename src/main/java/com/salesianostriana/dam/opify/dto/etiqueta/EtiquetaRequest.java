package com.salesianostriana.dam.opify.dto.etiqueta;

import com.salesianostriana.dam.opify.model.ColorEtiqueta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EtiquetaRequest(
        @NotBlank(message = "{validacion.obligatorio}") @Size(max = 40, message = "{validacion.tamano.max}") String nombre,
        @NotNull(message = "{validacion.obligatorio}") ColorEtiqueta color
) {}
