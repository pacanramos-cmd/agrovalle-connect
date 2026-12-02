package com.agrovalle.connect.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.connect.dto.NotificacionResponse;
import com.agrovalle.connect.service.NotificacionService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Pruebas de la capa REST de notificaciones (HU-12) con MockMvc.
 */
@ExtendWith(MockitoExtension.class)
class NotificacionControllerTest {

    @Mock
    private NotificacionService notificacionService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(new NotificacionController(notificacionService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listaLasNotificacionesDelUsuarioAutenticado() throws Exception {
        when(notificacionService.listar(7L)).thenReturn(List.of(new NotificacionResponse(1L, "NUEVA_ORDEN",
                "Nueva orden #99", 99L, false, Instant.parse("2026-12-02T15:00:00Z"))));

        mockMvc.perform(get("/api/v1/notificaciones")
                .principal(new UsernamePasswordAuthenticationToken(7L, null, List.of())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("NUEVA_ORDEN"))
                .andExpect(jsonPath("$[0].orden_id").value(99))
                .andExpect(jsonPath("$[0].leida").value(false));
    }

    @Test
    void sinNotificacionesDevuelveArregloVacio() throws Exception {
        when(notificacionService.listar(7L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/notificaciones")
                .principal(new UsernamePasswordAuthenticationToken(7L, null, List.of())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
