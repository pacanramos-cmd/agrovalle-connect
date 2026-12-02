package com.agrovalle.connect.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.connect.dto.PedidoItemResponse;
import com.agrovalle.connect.dto.PedidoRequest;
import com.agrovalle.connect.dto.PedidoResponse;
import com.agrovalle.connect.exception.InventarioInsuficienteException;
import com.agrovalle.connect.exception.ProductoNoEncontradoException;
import com.agrovalle.connect.service.PedidoService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Pruebas de la capa REST de órdenes de compra (HU-08) con MockMvc: validaciones y códigos HTTP. La seguridad
 * real se prueba en {@code FlujoDemoIntegracionTest}.
 */
@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    private static final String PEDIDO_VALIDO = """
            {"items":[{"producto_id":10,"cantidad":5}]}""";

    @Mock
    private PedidoService pedidoService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PedidoController(pedidoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private ResultActions crear(String cuerpo) throws Exception {
        return mockMvc.perform(post("/api/v1/pedidos")
                .principal(new UsernamePasswordAuthenticationToken(5L, null, List.of()))
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    @Test
    void creacionExitosaResponde201ConElIdDeLaOrden() throws Exception {
        PedidoResponse respuesta = new PedidoResponse(99L, "PENDIENTE", 7L,
                List.of(new PedidoItemResponse(10L, "Mango", new BigDecimal("5"), new BigDecimal("3500"),
                        new BigDecimal("17500"))),
                new BigDecimal("17500"), Instant.parse("2026-12-02T15:00:00Z"));
        when(pedidoService.crear(eq(5L), any(PedidoRequest.class))).thenReturn(respuesta);

        crear(PEDIDO_VALIDO)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(99))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.agricultor_id").value(7))
                .andExpect(jsonPath("$.items[0].producto_id").value(10))
                .andExpect(jsonPath("$.total").value(17500));
    }

    @Test
    void ordenSinProductosResponde400() throws Exception {
        crear("{\"items\":[]}").andExpect(status().isBadRequest());

        verify(pedidoService, never()).crear(any(), any());
    }

    @Test
    void cantidadCeroResponde400() throws Exception {
        crear("{\"items\":[{\"producto_id\":10,\"cantidad\":0}]}").andExpect(status().isBadRequest());

        verify(pedidoService, never()).crear(any(), any());
    }

    @Test
    void itemSinProductoResponde400() throws Exception {
        crear("{\"items\":[{\"cantidad\":5}]}").andExpect(status().isBadRequest());
    }

    @Test
    void cantidadSuperiorAlStockResponde400() throws Exception {
        when(pedidoService.crear(eq(5L), any(PedidoRequest.class)))
                .thenThrow(new InventarioInsuficienteException("La cantidad supera la disponible"));

        crear(PEDIDO_VALIDO).andExpect(status().isBadRequest());
    }

    @Test
    void productoInexistenteResponde404() throws Exception {
        when(pedidoService.crear(eq(5L), any(PedidoRequest.class)))
                .thenThrow(new ProductoNoEncontradoException(10L));

        crear(PEDIDO_VALIDO).andExpect(status().isNotFound());
    }
}
