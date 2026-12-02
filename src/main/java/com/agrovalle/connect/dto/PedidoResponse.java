package com.agrovalle.connect.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Orden de compra creada.
 *
 * @param id identificador único de la orden
 * @param estado estado actual, PENDIENTE al crearla
 * @param agricultorId agricultor que atenderá la orden
 * @param items líneas de la orden
 * @param total suma de los subtotales, en COP
 * @param creadoEn instante de creación
 */
public record PedidoResponse(
        Long id,
        String estado,
        @JsonProperty("agricultor_id") Long agricultorId,
        List<PedidoItemResponse> items,
        BigDecimal total,
        @JsonProperty("creado_en") Instant creadoEn) {
}
