package com.agrovalle.connect.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Datos públicos de un comprador registrado.
 *
 * @param id identificador del comprador
 * @param nombre nombre completo
 * @param correo correo registrado
 * @param ubicacionValle municipio del Valle del Cauca
 * @param direccionEntrega destino de las entregas
 */
public record CompradorResponse(
        Long id,
        String nombre,
        String correo,
        @JsonProperty("ubicacion_valle") String ubicacionValle,
        @JsonProperty("direccion_entrega") String direccionEntrega) {
}
