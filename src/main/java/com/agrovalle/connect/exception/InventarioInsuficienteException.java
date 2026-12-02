package com.agrovalle.connect.exception;

/**
 * Se lanza cuando se pide más cantidad de la disponible en una oferta (HU-08, responde 400).
 */
public class InventarioInsuficienteException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación de la cantidad faltante
     */
    public InventarioInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
