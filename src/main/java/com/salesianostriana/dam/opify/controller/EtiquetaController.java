package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaResponse;
import com.salesianostriana.dam.opify.service.EtiquetaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/etiquetas")
@RequiredArgsConstructor
public class EtiquetaController {

    private final EtiquetaService etiquetaService;

    /** Sin paginar: son pocas y el front las necesita todas para los filtros y selects. */
    @GetMapping
    public List<EtiquetaResponse> findAll() {
        return etiquetaService.findAll();
    }
}
