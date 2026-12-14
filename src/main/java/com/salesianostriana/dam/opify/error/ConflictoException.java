package com.salesianostriana.dam.opify.error;

/** Se traduce a 409: el dato choca con algo que ya existe (username repetido, etiqueta en uso...). */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
