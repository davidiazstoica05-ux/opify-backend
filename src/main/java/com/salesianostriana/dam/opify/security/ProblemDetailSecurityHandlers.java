package com.salesianostriana.dam.opify.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;

/**
 * Los errores 401/403 que ocurren DENTRO de los filtros de seguridad no llegan al
 * @RestControllerAdvice (aún no estamos en un controlador). Por eso los escribimos
 * aquí a mano, con el mismo formato Problem Details.
 */
@Component
@RequiredArgsConstructor
public class ProblemDetailSecurityHandlers {

    private final ObjectMapper objectMapper;

    public AuthenticationEntryPoint entryPoint() {
        return (request, response, ex) -> escribir(response, HttpStatus.UNAUTHORIZED,
                "No autenticado", "Hace falta un token válido para acceder a este recurso", "no-autenticado");
    }

    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, ex) -> escribir(response, HttpStatus.FORBIDDEN,
                "Acceso denegado", "No tienes permiso para acceder a este recurso", "acceso-denegado");
    }

    private void escribir(HttpServletResponse response, HttpStatus status,
                          String titulo, String detalle, String tipo) throws IOException {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalle);
        pd.setTitle(titulo);
        pd.setType(URI.create("https://opify.dam/errores/" + tipo));
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), pd);
    }
}
