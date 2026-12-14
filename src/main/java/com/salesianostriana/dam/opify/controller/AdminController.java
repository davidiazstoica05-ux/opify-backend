package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.dto.estadisticas.AdminResumenResponse;
import com.salesianostriana.dam.opify.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Todo /admin/** exige rol ADMIN (ver SecurityConfig). */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/resumen")
    public AdminResumenResponse resumen() {
        return adminService.resumen();
    }
}
