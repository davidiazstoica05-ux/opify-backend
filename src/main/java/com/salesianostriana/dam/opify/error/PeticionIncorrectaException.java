package com.salesianostriana.dam.opify.error;

/**
 * Se traduce a 400 para reglas que no cubre Bean Validation (p. ej. contraseñas que no coinciden).
 * Recibe la clave de messages.properties y, si el mensaje tiene {0}, {1}..., sus argumentos.
 */
public class PeticionIncorrectaException extends ExcepcionConClave {

    public PeticionIncorrectaException(String clave, Object... argumentos) {
        super(clave, argumentos);
    }
}
