package com.agrovalle.connect.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.connect.dto.CompradorResponse;
import com.agrovalle.connect.dto.RegistroCompradorRequest;
import com.agrovalle.connect.exception.RecursoDuplicadoException;
import com.agrovalle.connect.service.CompradorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Pruebas de la capa REST del registro de compradores con MockMvc.
 */
@ExtendWith(MockitoExtension.class)
class CompradorControllerTest {

    private static final String REGISTRO_VALIDO = """
            {"nombre":"Luis Gomez","ubicacion_valle":"Cali","direccion_entrega":"Calle 5 # 10-20",
             "correo":"luis@correo.com","contrasena":"clave12345"}""";

    @Mock
    private CompradorService compradorService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CompradorController(compradorService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private ResultActions registrar(String cuerpo) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/register-comprador")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    @Test
    void registroExitosoResponde201() throws Exception {
        when(compradorService.registrar(any(RegistroCompradorRequest.class))).thenReturn(
                new CompradorResponse(5L, "Luis Gomez", "luis@correo.com", "Cali", "Calle 5 # 10-20"));

        registrar(REGISTRO_VALIDO)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.ubicacion_valle").value("Cali"))
                .andExpect(jsonPath("$.direccion_entrega").value("Calle 5 # 10-20"));
    }

    @Test
    void correoInvalidoResponde400() throws Exception {
        registrar(REGISTRO_VALIDO.replace("luis@correo.com", "no-es-correo")).andExpect(status().isBadRequest());

        verify(compradorService, never()).registrar(any());
    }

    @Test
    void correoDuplicadoResponde409() throws Exception {
        when(compradorService.registrar(any(RegistroCompradorRequest.class)))
                .thenThrow(new RecursoDuplicadoException("El correo ya está registrado"));

        registrar(REGISTRO_VALIDO).andExpect(status().isConflict());
    }
}
