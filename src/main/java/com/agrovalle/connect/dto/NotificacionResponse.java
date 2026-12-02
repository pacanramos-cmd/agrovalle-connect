package com.agrovalle.connect.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

/**
 * Notificación de un usuario.
 *
 * @param id identificador de la notificación
 * @param tipo tipo: NUEVA_ORDEN, ORDEN_ACTUALIZADA o CONTACTO
 * @param mensaje texto del aviso
 * @param ordenId orden relacionada, o nulo si no aplica
 * @param leida si el usuario ya la leyó
 * @param creadaEn instante de creación
 */
public record NotificacionResponse(
        Long id,
        String tipo,
        String mensaje,
        @JsonProperty("orden_id") Long ordenId,
        boolean leida,
        @JsonProperty("creada_en") Instant creadaEn) {
}
