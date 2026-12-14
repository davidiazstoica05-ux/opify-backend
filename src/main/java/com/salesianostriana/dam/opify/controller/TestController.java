package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.test.TestDetalleResponse;
import com.salesianostriana.dam.opify.dto.test.TestResumenResponse;
import com.salesianostriana.dam.opify.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tests")
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;

    /** GET /tests?page=0&size=10&sort=nombre,asc */
    @GetMapping
    public PageResponse<TestResumenResponse> findAll(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        return testService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public TestDetalleResponse findById(@PathVariable Long id) {
        return testService.findById(id);
    }
}
