package com.salesianostriana.dam.opify.error;

/**
 * Se traduce a 409: el dato choca con algo que ya existe (username repetido, etiqueta en uso...).
 * Recibe la clave de messages.properties, p. ej. new ConflictoException("error.usuario.email-repetido").
 */
public class ConflictoException extends ExcepcionConClave {

    public ConflictoException(String clave, Object... argumentos) {
        super(clave, argumentos);
    }
}
