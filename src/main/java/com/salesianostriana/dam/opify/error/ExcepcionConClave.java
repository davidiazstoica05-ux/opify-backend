package com.salesianostriana.dam.opify.error;

/**
 * Base de nuestras excepciones de negocio: llevan la CLAVE del mensaje (de messages.properties)
 * y sus argumentos, no el texto. El texto lo resuelve GlobalExceptionHandler con el MessageSource,
 * que es el único sitio que traduce claves. Así los servicios no saben nada de idiomas ni de textos.
 *
 * getMessage() devuelve la clave: en los logs se ve qué error fue (error.usuario.email-repetido).
 */
public abstract class ExcepcionConClave extends RuntimeException {

    private final String clave;
    private final Object[] argumentos;

    protected ExcepcionConClave(String clave, Object... argumentos) {
        super(clave);
        this.clave = clave;
        this.argumentos = argumentos;
    }

    public String getClave() {
        return clave;
    }

    public Object[] getArgumentos() {
        return argumentos.clone();
    }
}
