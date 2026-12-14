package com.salesianostriana.dam.opify.dto.etiqueta;

import com.salesianostriana.dam.opify.model.ColorEtiqueta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EtiquetaRequest(
        @NotBlank @Size(max = 40) String nombre,
        @NotNull ColorEtiqueta color
) {}
