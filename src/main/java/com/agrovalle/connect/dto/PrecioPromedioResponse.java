package com.agrovalle.connect.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * Precio promedio regional de un producto (HU-03). Sin transacciones recientes el promedio es nulo y se omite
 * del JSON; en su lugar viaja un mensaje.
 *
 * @param producto tipo de producto consultado
 * @param precioPromedio media aritmética de los precios unitarios, en COP, o nulo sin datos
 * @param moneda siempre COP
 * @param transacciones cantidad de transacciones consideradas
 * @param ventanaHoras horas hacia atrás que cubre el cálculo
 * @param mensaje aclaración cuando no hay datos suficientes
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PrecioPromedioResponse(
        String producto,
        @JsonProperty("precio_promedio") BigDecimal precioPromedio,
        String moneda,
        int transacciones,
        @JsonProperty("ventana_horas") int ventanaHoras,
        String mensaje) {
}
