package com.salesianostriana.dam.opify.error;

/**
 * Se traduce a 404 en GlobalExceptionHandler. Mensaje: error.entidad.no-encontrada ("No existe {0} con id {1}").
 * Se mantiene el constructor (entidad, id) para no tocar todas las llamadas.
 */
public class EntidadNoEncontradaException extends ExcepcionConClave {

    public EntidadNoEncontradaException(String entidad, Object id) {
        // El id como texto: MessageFormat formatearía el número 1234 como "1.234"
        super("error.entidad.no-encontrada", entidad, String.valueOf(id));
    }
}
