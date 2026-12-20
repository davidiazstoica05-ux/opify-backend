package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.test.TestDetalleResponse;
import com.salesianostriana.dam.opify.dto.test.TestRequest;
import com.salesianostriana.dam.opify.dto.test.TestResumenResponse;
import com.salesianostriana.dam.opify.model.Tamano;
import com.salesianostriana.dam.opify.service.TestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tests")
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;

    /**
     * GET /tests?q=&etiqueta=&publicado=&tamano=&page=0&size=10&sort=nombre,asc
     * etiqueta = id; publicado (true/false) solo filtra para el ADMIN.
     * tamano = CORTO, MEDIO o LARGO; otro valor da 400 (Spring no lo puede convertir al enum).
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public PageResponse<TestResumenResponse> findAll(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long etiqueta,
            @RequestParam(required = false) Boolean publicado,
            @RequestParam(required = false) Tamano tamano,
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        return testService.findAll(q, etiqueta, publicado, tamano, pageable);
    }

    @GetMapping("/{id}")
    public TestDetalleResponse findById(@PathVariable Long id) {
        return testService.findById(id);
    }

    /** A4: crear un test. 400 si alguna pregunta o etiqueta no existe o hay preguntas repetidas. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TestDetalleResponse crear(@Valid @RequestBody TestRequest request) {
        return testService.crear(request);
    }

    /** A4: editar. 409 si ya se ha realizado y se cambia algo que afecta a la nota. */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TestDetalleResponse actualizar(@PathVariable Long id, @Valid @RequestBody TestRequest request) {
        return testService.actualizar(id, request);
    }

    /** A5: borrar. 409 si ya se ha realizado alguna vez. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(@PathVariable Long id) {
        testService.eliminar(id);
    }
}
