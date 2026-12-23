package com.salesianostriana.dam.opify.dto.pregunta;

import com.salesianostriana.dam.opify.model.EstadoPregunta;
import com.salesianostriana.dam.opify.model.Tema;
import com.salesianostriana.dam.opify.model.TipoPregunta;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

/**
 * Filtros de GET /preguntas (#37, pantallas A6b–A6e). Todos opcionales y combinables:
 * null = sin ese filtro. Spring rellena el record con los parámetros de la URL
 * (?texto=&tema=&etiquetas=1,4&tipo=&estado=&minUsos=&desde=&hasta=).
 * Un enum mal escrito o minUsos negativo dan 400 con la lista de errores.
 */
public record PreguntaFiltro(
        String texto,
        Tema tema,
        List<Long> etiquetas,
        TipoPregunta tipo,
        EstadoPregunta estado,
        @Min(value = 0, message = "{validacion.minimo}") Integer minUsos,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
) {}
