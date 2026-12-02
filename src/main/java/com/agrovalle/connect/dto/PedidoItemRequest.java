package com.agrovalle.connect.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Línea de una solicitud de orden.
 *
 * @param productoId identificador de la oferta que se quiere comprar
 * @param cantidad cantidad solicitada, mayor que cero
 */
public record PedidoItemRequest(
        @NotNull @JsonProperty("producto_id") Long productoId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal cantidad) {
}
