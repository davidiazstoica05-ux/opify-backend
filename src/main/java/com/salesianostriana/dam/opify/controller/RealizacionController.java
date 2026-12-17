package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.realizacion.FinalizarRealizacionRequest;
import com.salesianostriana.dam.opify.dto.realizacion.RealizacionDetalleResponse;
import com.salesianostriana.dam.opify.dto.realizacion.RealizacionEnCursoResponse;
import com.salesianostriana.dam.opify.service.RealizacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Rutas completas en cada método: iniciar cuelga de /tests y así no tocamos TestController. */
@RestController
@RequiredArgsConstructor
public class RealizacionController {

    private final RealizacionService realizacionService;

    @PostMapping("/tests/{testId}/realizaciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('USER')")
    public RealizacionEnCursoResponse iniciar(@PathVariable Long testId) {
        return realizacionService.iniciar(testId);
    }

    @PostMapping("/realizaciones/{id}/finalizar")
    @PreAuthorize("hasRole('USER')")
    public RealizacionDetalleResponse finalizar(@PathVariable Long id,
                                                @Valid @RequestBody FinalizarRealizacionRequest request) {
        return realizacionService.finalizar(id, request);
    }

    @GetMapping("/realizaciones/{id}")
    @PreAuthorize("isAuthenticated()")
    public RealizacionDetalleResponse findById(@PathVariable Long id) {
        return realizacionService.findById(id);
    }
}
