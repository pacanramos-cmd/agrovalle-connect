package com.agrovalle.connect.model;

/**
 * Tipos de notificación (columna {@code tipo} de {@code notificacion}). Los valores coinciden con la
 * restricción CHECK del esquema.
 */
public enum TipoNotificacion {
    NUEVA_ORDEN,
    ORDEN_ACTUALIZADA,
    CONTACTO
}
