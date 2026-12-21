package com.salesianostriana.dam.opify.controller;


import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaFiltro;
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

    /**
     * #37 · GET /preguntas?texto=&tema=&etiquetas=1,4&tipo=&estado=&minUsos=&desde=&hasta=
     *                      &page=0&size=10&sort=vecesUsada,desc
     * Todos los filtros son opcionales y combinables (ver PreguntaFiltro y PreguntaSpecs).
     * Sin filtros, totalElements es el total del banco (cabecera de A6).
     */
    @GetMapping
    public PageResponse<PreguntaResponse> findAll(
            @Valid PreguntaFiltro filtro,
            @PageableDefault(size = 10, sort = "fechaActualizacion", direction = Sort.Direction.DESC) Pageable pageable) {
        return preguntaService.buscar(filtro, pageable);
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
