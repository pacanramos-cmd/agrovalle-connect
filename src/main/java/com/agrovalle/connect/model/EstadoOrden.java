package com.agrovalle.connect.model;

/**
 * Estados del ciclo de vida de una orden de compra (columna {@code estado} de {@code orden_compra}). Los
 * valores coinciden con la restricción CHECK del esquema.
 */
public enum EstadoOrden {
    PENDIENTE,
    ALISTADA,
    DESPACHO_PROGRAMADO,
    ENTREGADA,
    CANCELADA
}
