package com.agrovalle.connect.mapper;

import com.agrovalle.connect.dto.PedidoItemResponse;
import com.agrovalle.connect.dto.PedidoResponse;
import com.agrovalle.connect.model.OrdenCompra;
import com.agrovalle.connect.model.OrdenItem;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Convierte una orden y sus líneas en la respuesta de la API.
 */
@Component
public class PedidoMapper {

    /**
     * Arma la respuesta de una orden.
     *
     * @param orden orden guardada
     * @param items líneas de la orden
     * @param total suma de los subtotales
     * @return la respuesta
     */
    public PedidoResponse aRespuesta(OrdenCompra orden, List<OrdenItem> items, BigDecimal total) {
        List<PedidoItemResponse> lineas = items.stream()
                .map(item -> new PedidoItemResponse(item.getId().getProductoId(),
                        item.getProducto().getTipoProducto().getNombre(), item.getCantidad(),
                        item.getPrecioUnitario(), item.getSubtotal()))
                .toList();
        return new PedidoResponse(orden.getId(), orden.getEstado(), orden.getAgricultor().getId(), lineas, total,
                orden.getCreadoEn());
    }
}
