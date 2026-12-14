package com.salesianostriana.dam.opify.error;

/** Se traduce a 404 en GlobalExceptionHandler. */
public class EntidadNoEncontradaException extends RuntimeException {

    public EntidadNoEncontradaException(String entidad, Object id) {
        super("No existe %s con id %s".formatted(entidad, id));
    }
}
