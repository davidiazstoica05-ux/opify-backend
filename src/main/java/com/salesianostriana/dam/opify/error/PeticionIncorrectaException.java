package com.salesianostriana.dam.opify.error;

/** Se traduce a 400 para reglas que no cubre Bean Validation (p. ej. contraseñas que no coinciden). */
public class PeticionIncorrectaException extends RuntimeException {

    public PeticionIncorrectaException(String mensaje) {
        super(mensaje);
    }
}
