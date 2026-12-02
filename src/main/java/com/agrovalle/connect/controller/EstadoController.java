package com.agrovalle.connect.controller;

import com.agrovalle.connect.dto.EstadoResponse;
import java.time.Clock;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Chequeo de salud público del servicio desplegado. Lo consulta el pipeline de despliegue continuo para
 * comprobar que la versión nueva responde 200 OK, y la plataforma de hosting como "health check".
 */
@RestController
@RequestMapping("/api/v1/estado")
public class EstadoController {

    private final Clock reloj;
    private final String version;

    /**
     * Crea el controlador.
     *
     * @param reloj fuente de la hora actual
     * @param version versión del servicio, configurable con la variable APP_VERSION
     */
    public EstadoController(Clock reloj, @Value("${app.version:dev}") String version) {
        this.reloj = reloj;
        this.version = version;
    }

    /**
     * Indica que el servicio está activo.
     *
     * @return estado UP con la hora del servidor
     */
    @GetMapping
    public EstadoResponse estado() {
        return new EstadoResponse("UP", "agrovalle-connect", version, Instant.now(reloj));
    }
}
