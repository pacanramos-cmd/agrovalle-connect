package com.agrovalle.connect.exception;

/**
 * Se lanza cuando los datos de una solicitud rompen una regla de negocio (responde 400).
 */
public class DatosInvalidosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación de la regla incumplida
     */
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
