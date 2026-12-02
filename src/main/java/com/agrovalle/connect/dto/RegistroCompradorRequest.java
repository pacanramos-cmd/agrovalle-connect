package com.agrovalle.connect.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Solicitud de registro de un comprador.
 *
 * @param nombre nombre completo
 * @param ubicacionValle municipio del Valle del Cauca donde recibe los pedidos
 * @param direccionEntrega destino de las entregas
 * @param correo correo único
 * @param contrasena contraseña en texto plano; se cifra con BCrypt y nunca se imprime
 */
public record RegistroCompradorRequest(
        @NotBlank @Size(max = ReglasValidacion.LONGITUD_NOMBRE) String nombre,
        @NotBlank @Size(max = ReglasValidacion.LONGITUD_MUNICIPIO)
        @JsonProperty("ubicacion_valle") String ubicacionValle,
        @NotBlank @Size(max = ReglasValidacion.LONGITUD_DIRECCION)
        @JsonProperty("direccion_entrega") String direccionEntrega,
        @NotBlank @Email @Size(max = ReglasValidacion.LONGITUD_CORREO) String correo,
        @NotBlank @Size(min = ReglasValidacion.CONTRASENA_MINIMA, max = ReglasValidacion.CONTRASENA_MAXIMA)
        String contrasena) {

    @Override
    public String toString() {
        return "RegistroCompradorRequest[nombre=" + nombre + ", ubicacionValle=" + ubicacionValle
                + ", correo=" + correo + ", contrasena=***]";
    }
}
