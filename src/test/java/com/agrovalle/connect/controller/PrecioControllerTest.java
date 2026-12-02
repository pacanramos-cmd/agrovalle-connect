package com.agrovalle.connect.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.connect.dto.PrecioPromedioResponse;
import com.agrovalle.connect.exception.DatosInvalidosException;
import com.agrovalle.connect.service.PrecioService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Pruebas de la capa REST del precio promedio regional (HU-03) con MockMvc.
 */
@ExtendWith(MockitoExtension.class)
class PrecioControllerTest {

    @Mock
    private PrecioService precioService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PrecioController(precioService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void conTransaccionesResponde200ConElPromedioEnCop() throws Exception {
        when(precioService.promedio("Café")).thenReturn(
                new PrecioPromedioResponse("Café", new BigDecimal("3500.00"), "COP", 3, 24, null));

        mockMvc.perform(get("/api/v1/precios/promedio").param("producto", "Café"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.producto").value("Café"))
                .andExpect(jsonPath("$.precio_promedio").value(3500.00))
                .andExpect(jsonPath("$.moneda").value("COP"))
                .andExpect(jsonPath("$.transacciones").value(3))
                .andExpect(jsonPath("$.mensaje").doesNotExist());
    }

    @Test
    void sinTransaccionesResponde200ConMensaje() throws Exception {
        when(precioService.promedio("Mango")).thenReturn(
                new PrecioPromedioResponse("Mango", null, "COP", 0, 24, "No existen datos suficientes"));

        mockMvc.perform(get("/api/v1/precios/promedio").param("producto", "Mango"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio_promedio").doesNotExist())
                .andExpect(jsonPath("$.mensaje").value("No existen datos suficientes"));
    }

    @Test
    void productoEnBlancoResponde400() throws Exception {
        when(precioService.promedio(" ")).thenThrow(new DatosInvalidosException("El producto es obligatorio"));

        mockMvc.perform(get("/api/v1/precios/promedio").param("producto", " "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sinParametroProductoResponde400() throws Exception {
        mockMvc.perform(get("/api/v1/precios/promedio")).andExpect(status().isBadRequest());
    }
}
