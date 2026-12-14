package com.salesianostriana.dam.opify.error;

import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * Gestión unificada de errores con Problem Details (RFC 9457), como pide el guion.
 * Todas las respuestas de error tienen la misma forma:
 * { "type", "title", "status", "detail", "instance", ...propiedades extra }
 *
 * Heredamos de ResponseEntityExceptionHandler para que los errores que lanza
 * el propio Spring (JSON mal formado, método no permitido...) también salgan así.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String BASE_TYPE = "https://opify.dam/errores/";

    @ExceptionHandler(EntidadNoEncontradaException.class)
    public ProblemDetail handleNoEncontrada(EntidadNoEncontradaException ex) {
        return problema(HttpStatus.NOT_FOUND, "Entidad no encontrada", ex.getMessage(), "no-encontrada");
    }

    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail handleConflicto(ConflictoException ex) {
        return problema(HttpStatus.CONFLICT, "Conflicto con datos existentes", ex.getMessage(), "conflicto");
    }

    @ExceptionHandler(PeticionIncorrectaException.class)
    public ProblemDetail handlePeticionIncorrecta(PeticionIncorrectaException ex) {
        return problema(HttpStatus.BAD_REQUEST, "Petición incorrecta", ex.getMessage(), "peticion-incorrecta");
    }

    @ExceptionHandler({BadCredentialsException.class, DisabledException.class})
    public ProblemDetail handleCredenciales(RuntimeException ex) {
        return problema(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas",
                "Usuario o contraseña incorrectos, o cuenta desactivada", "credenciales");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccesoDenegado(AccessDeniedException ex) {
        return problema(HttpStatus.FORBIDDEN, "Acceso denegado",
                "No tienes permiso para realizar esta acción", "acceso-denegado");
    }

    /** Errores de @Valid: añadimos la lista de campos que fallan para que el front los pinte. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        ProblemDetail pd = problema(HttpStatus.BAD_REQUEST, "Datos no válidos",
                "Hay campos con errores de validación", "validacion");
        List<Map<String, Object>> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.<String, Object>of(
                        "campo", fe.getField(),
                        "mensaje", fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "valor no válido"))
                .toList();
        pd.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(pd);
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalle, String tipo) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalle);
        pd.setTitle(titulo);
        pd.setType(URI.create(BASE_TYPE + tipo));
        return pd;
    }
}
