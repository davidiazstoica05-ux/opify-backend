package com.salesianostriana.dam.opify.controller;


import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaResponse;
import com.salesianostriana.dam.opify.service.PreguntaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/preguntas")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class PreguntaController {

    private final PreguntaService preguntaService;

    @GetMapping
    public PageResponse<PreguntaResponse> findAllTexto(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,@RequestParam(required = false) String texto) {
        return preguntaService.obtenerPreguntaTexto(texto,pageable) ;
    }
}
