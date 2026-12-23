package com.salesianostriana.dam.opify.error;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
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
 *
 * Los textos NO están aquí: están en messages.properties. Este es el único sitio que convierte
 * una clave (error.usuario.email-repetido) en su texto, con el MessageSource que Spring Boot crea
 * al encontrar ese archivo. Los servicios solo lanzan la excepción con la clave.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String BASE_TYPE = "https://opify.dam/errores/";

    private final MessageSource mensajes;

    public GlobalExceptionHandler(MessageSource mensajes) {
        this.mensajes = mensajes;
    }

    @ExceptionHandler(EntidadNoEncontradaException.class)
    public ProblemDetail handleNoEncontrada(EntidadNoEncontradaException ex) {
        return problema(HttpStatus.NOT_FOUND, "error.titulo.no-encontrada", texto(ex), "no-encontrada");
    }

    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail handleConflicto(ConflictoException ex) {
        return problema(HttpStatus.CONFLICT, "error.titulo.conflicto", texto(ex), "conflicto");
    }

    @ExceptionHandler(PeticionIncorrectaException.class)
    public ProblemDetail handlePeticionIncorrecta(PeticionIncorrectaException ex) {
        return problema(HttpStatus.BAD_REQUEST, "error.titulo.peticion-incorrecta", texto(ex), "peticion-incorrecta");
    }

    /**
     * 403 de una regla de negocio (p. ej. borrar una realización de otro usuario).
     * Mantiene el formato que tenía cuando era un ResponseStatusException: type about:blank
     * y el title estándar de HTTP ("Forbidden"); solo el detalle sale de messages.properties.
     */
    @ExceptionHandler(AccesoProhibidoException.class)
    public ProblemDetail handleAccesoProhibido(AccesoProhibidoException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, texto(ex));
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
        return problema(HttpStatus.UNAUTHORIZED, "error.titulo.no-autenticado",
                texto("error.auth.credenciales-incorrectas"), "credenciales-incorrectas");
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
        return problema(HttpStatus.FORBIDDEN, "error.titulo.sin-permiso",
                texto("error.auth.sin-permiso"), "sin-permiso");
    }

    private ProblemDetail noAutenticado() {
        return problema(HttpStatus.UNAUTHORIZED, "error.titulo.no-autenticado",
                texto("error.auth.no-autenticado"), "no-autenticado");
    }

    /**
     * Errores de @Valid: añadimos la lista de campos que fallan para que el front los pinte.
     * El mensaje de cada campo ya viene resuelto: Bean Validation busca el message = "{clave}"
     * de la anotación en messages.properties y rellena {min}, {max}... antes de llegar aquí.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        ProblemDetail pd = problema(HttpStatus.BAD_REQUEST, "error.titulo.validacion",
                texto("error.validacion.detalle"), "validacion");
        String valorNoValido = texto("error.validacion.valor-no-valido");
        List<Map<String, Object>> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.<String, Object>of(
                        "campo", fe.getField(),
                        "mensaje", fe.getDefaultMessage() != null ? fe.getDefaultMessage() : valorNoValido))
                .toList();
        pd.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(pd);
    }

    /** claveTitulo se resuelve aquí; detalle ya llega como texto (con texto(...)). */
    private ProblemDetail problema(HttpStatus status, String claveTitulo, String detalle, String tipo) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalle);
        pd.setTitle(texto(claveTitulo));
        pd.setType(URI.create(BASE_TYPE + tipo));
        return pd;
    }

    /** Texto de una de nuestras excepciones: su clave con sus argumentos. */
    private String texto(ExcepcionConClave ex) {
        return texto(ex.getClave(), ex.getArgumentos());
    }

    /**
     * Busca la clave en messages.properties en el idioma de la petición (fijo a "es").
     * Si la clave no existe, getMessage lanza NoSuchMessageException: preferimos que falle
     * a enseñar un texto raro. MensajesPropertiesTests lo detecta antes, en el build.
     */
    private String texto(String clave, Object... argumentos) {
        return mensajes.getMessage(clave, argumentos, LocaleContextHolder.getLocale());
    }
}
