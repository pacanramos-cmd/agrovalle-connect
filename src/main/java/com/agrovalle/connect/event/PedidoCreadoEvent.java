package com.agrovalle.connect.event;

import java.math.BigDecimal;

/**
 * Evento de dominio que se publica cuando un comprador crea una orden (patrón Observer con
 * {@code ApplicationEventPublisher}). Lo observa el listener que genera la notificación del agricultor
 * (HU-12).
 *
 * @param ordenId identificador de la orden creada
 * @param compradorId comprador que la solicitó
 * @param agricultorId agricultor que debe atenderla
 * @param total valor total de la orden en COP
 */
public record PedidoCreadoEvent(Long ordenId, Long compradorId, Long agricultorId, BigDecimal total) {
}
