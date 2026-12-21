package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaRequest;
import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaResponse;
import com.salesianostriana.dam.opify.service.EtiquetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public EtiquetaResponse create(@Valid @RequestBody EtiquetaRequest request) {
        return etiquetaService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EtiquetaResponse update(@PathVariable Long id, @Valid @RequestBody EtiquetaRequest request) {
        return etiquetaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        etiquetaService.eliminar(id);
    }
}
