package com.agrovalle.connect.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Pruebas del chequeo de salud que usa el pipeline de despliegue continuo.
 */
class EstadoControllerTest {

    private final Clock reloj = Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"), ZoneId.of("America/Bogota"));
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new EstadoController(reloj, "3.0.0")).build();

    @Test
    void estadoResponde200ConServicioVersionYHora() throws Exception {
        mockMvc.perform(get("/api/v1/estado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("UP"))
                .andExpect(jsonPath("$.servicio").value("agrovalle-connect"))
                .andExpect(jsonPath("$.version").value("3.0.0"))
                .andExpect(jsonPath("$.hora").exists());
    }
}
