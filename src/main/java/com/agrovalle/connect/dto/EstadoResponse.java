package com.agrovalle.connect.dto;

import java.time.Instant;

/**
 * Respuesta del chequeo de salud del servicio ({@code GET /api/v1/estado}).
 *
 * @param estado {@code UP} cuando el servicio atiende peticiones
 * @param servicio nombre de la aplicación
 * @param version versión del servicio desplegado
 * @param hora instante en que se generó la respuesta
 */
public record EstadoResponse(String estado, String servicio, String version, Instant hora) {
}
