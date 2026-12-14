package com.salesianostriana.dam.opify.dto.pregunta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OpcionRequest(
        @NotBlank @Size(max = 500) String texto,
        boolean correcta
) {}
