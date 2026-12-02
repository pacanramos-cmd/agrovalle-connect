package com.agrovalle.connect.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Solicitud de creación de una orden de compra (HU-08). Todos los productos deben ser del mismo agricultor.
 *
 * @param items productos y cantidades solicitados
 */
public record PedidoRequest(
        @NotEmpty @Size(max = ReglasValidacion.MAXIMO_ITEMS_ORDEN) @Valid List<PedidoItemRequest> items) {
}
