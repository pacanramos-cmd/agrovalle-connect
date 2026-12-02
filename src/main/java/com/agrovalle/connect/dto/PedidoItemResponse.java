package com.agrovalle.connect.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * Línea de una orden creada.
 *
 * @param productoId identificador de la oferta
 * @param tipo tipo de producto
 * @param cantidad cantidad pedida
 * @param precioUnitario precio por unidad copiado al momento de la compra, en COP
 * @param subtotal cantidad por precio unitario, en COP
 */
public record PedidoItemResponse(
        @JsonProperty("producto_id") Long productoId,
        String tipo,
        BigDecimal cantidad,
        @JsonProperty("precio_unitario") BigDecimal precioUnitario,
        BigDecimal subtotal) {
}
