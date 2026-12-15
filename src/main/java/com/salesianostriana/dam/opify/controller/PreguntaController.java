package com.salesianostriana.dam.opify.controller;


import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaRequest;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaResponse;
import com.salesianostriana.dam.opify.service.PreguntaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/{id}")
    public PreguntaResponse findById(@PathVariable Long id) {
        return preguntaService.obtenerPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PreguntaResponse create(@Valid @RequestBody PreguntaRequest request) {
        return preguntaService.crear(request);
    }

    @PutMapping("/{id}")
    public PreguntaResponse update(@PathVariable Long id,@Valid @RequestBody PreguntaRequest request){

        return preguntaService.actualizar(id,request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        preguntaService.eliminar(id);
    }


}
