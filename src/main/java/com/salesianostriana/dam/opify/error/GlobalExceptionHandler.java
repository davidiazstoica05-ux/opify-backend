package com.salesianostriana.dam.opify.error;

import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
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
 * Todas las opciones de error tienen la misma forma:
 * { "type", "title", "status", "detail", "instance", ...propiedades extra }
 *
 * Heredamos de ResponseEntityExceptionHandler para que los errores que lanza
 * el propio Spring (JSON mal formado, método no permitido...) también salgan así.
 *
 * Para un error nuevo: crea su excepción en este paquete y añade aquí su @ExceptionHandler
 * con el mismo método problema(...). Así toda la API responde con el mismo formato.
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

    /**
     * 401: no hay usuario autenticado (sin token, o token caducado o manipulado).
     * Llega desde ProblemDetailSecurityHandlers cuando Spring Security corta la petición.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleNoAutenticado(AuthenticationException ex) {
        return noAutenticado();
    }

    /**
     * 401 del login. Mismo mensaje para usuario inexistente, contraseña mala o cuenta
     * desactivada: así no revelamos qué usuarios existen. Spring elige este handler
     * antes que el de AuthenticationException por ser más específico.
     */
    @ExceptionHandler({BadCredentialsException.class, DisabledException.class})
    public ProblemDetail handleLoginFallido(AuthenticationException ex) {
        return problema(HttpStatus.UNAUTHORIZED, "No autenticado",
                "Usuario o contraseña incorrectos", "credenciales-incorrectas");
    }

    /**
     * 403: el usuario está autenticado pero su rol no le deja (URL o @PreAuthorize).
     * Si quien llama es anónimo, en realidad le falta iniciar sesión: respondemos 401.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccesoDenegado(AccessDeniedException ex) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken) {
            return noAutenticado();
        }
        return problema(HttpStatus.FORBIDDEN, "Acceso denegado",
                "No tienes permiso para realizar esta acción", "sin-permiso");
    }

    private ProblemDetail noAutenticado() {
        return problema(HttpStatus.UNAUTHORIZED, "No autenticado",
                "Necesitas iniciar sesión para acceder a este recurso", "no-autenticado");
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
