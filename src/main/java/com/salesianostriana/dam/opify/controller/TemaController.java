package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.tema.TemaResponse;
import com.salesianostriana.dam.opify.model.Tema;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * #37 · GET /temas: el temario para los selectores del front (filtro del banco y formulario A8).
 * Sin service: el temario es un enum fijo, no hay nada que consultar en la BD.
 */
@RestController
@RequestMapping("/temas")
@PreAuthorize("isAuthenticated()")
public class TemaController {

    @GetMapping
    public List<TemaResponse> findAll() {
        return Arrays.stream(Tema.values())
                .sorted(Comparator.comparingInt(Tema::getNumero))
                .map(TemaResponse::of)
                .toList();
    }
}
