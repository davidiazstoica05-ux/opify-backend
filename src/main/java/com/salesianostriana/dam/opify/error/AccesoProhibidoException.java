package com.salesianostriana.dam.opify.error;

/**
 * Se traduce a 403 cuando una regla de negocio no deja hacer algo sobre un recurso ajeno
 * (p. ej. borrar una realización de otro usuario). Es distinto del 403 por rol (AccessDeniedException).
 */
public class AccesoProhibidoException extends ExcepcionConClave {

    public AccesoProhibidoException(String clave, Object... argumentos) {
        super(clave, argumentos);
    }
}
