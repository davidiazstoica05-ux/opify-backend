package com.salesianostriana.dam.opify.dto.pregunta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OpcionRequest(
        @NotBlank(message = "{validacion.obligatorio}") @Size(max = 500, message = "{validacion.tamano.max}") String texto,
        boolean correcta
) {}
