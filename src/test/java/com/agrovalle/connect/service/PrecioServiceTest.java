package com.agrovalle.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.dto.PrecioPromedioResponse;
import com.agrovalle.connect.exception.DatosInvalidosException;
import com.agrovalle.connect.repository.OrdenItemRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas unitarias del cálculo del precio promedio regional (HU-03).
 */
@ExtendWith(MockitoExtension.class)
class PrecioServiceTest {

    private static final Instant AHORA = Instant.parse("2026-12-02T15:00:00Z");

    @Mock
    private OrdenItemRepository ordenItemRepository;

    private PrecioService servicio;

    @BeforeEach
    void crearServicio() {
        servicio = new PrecioService(ordenItemRepository, Clock.fixed(AHORA, ZoneId.of("America/Bogota")));
    }

    @Test
    void calculaLaMediaAritmeticaExactaEnCop() {
        when(ordenItemRepository.preciosDesde(eq("Café"), any(Instant.class), eq("CANCELADA")))
                .thenReturn(List.of(new BigDecimal("3000"), new BigDecimal("3500"), new BigDecimal("4000")));

        PrecioPromedioResponse respuesta = servicio.promedio("  Café ");

        assertEquals("Café", respuesta.producto());
        assertEquals(new BigDecimal("3500.00"), respuesta.precioPromedio());
        assertEquals("COP", respuesta.moneda());
        assertEquals(3, respuesta.transacciones());
        assertEquals(24, respuesta.ventanaHoras());
        assertNull(respuesta.mensaje());
    }

    @Test
    void redondeaAlCentavoConHalfUp() {
        when(ordenItemRepository.preciosDesde(eq("Mango"), any(Instant.class), eq("CANCELADA")))
                .thenReturn(List.of(new BigDecimal("100"), new BigDecimal("101")));

        assertEquals(new BigDecimal("100.50"), servicio.promedio("Mango").precioPromedio());
    }

    @Test
    void consideraSoloLasUltimas24Horas() {
        when(ordenItemRepository.preciosDesde(eq("Mango"), any(Instant.class), eq("CANCELADA")))
                .thenReturn(List.of(new BigDecimal("100")));

        servicio.promedio("Mango");

        ArgumentCaptor<Instant> desde = ArgumentCaptor.forClass(Instant.class);
        verify(ordenItemRepository).preciosDesde(eq("Mango"), desde.capture(), eq("CANCELADA"));
        assertEquals(Instant.parse("2026-12-01T15:00:00Z"), desde.getValue());
    }

    @Test
    void sinTransaccionesInformaQueNoHayDatosSuficientes() {
        when(ordenItemRepository.preciosDesde(eq("Mango"), any(Instant.class), eq("CANCELADA")))
                .thenReturn(List.of());

        PrecioPromedioResponse respuesta = servicio.promedio("Mango");

        assertNull(respuesta.precioPromedio());
        assertEquals(0, respuesta.transacciones());
        assertNotNull(respuesta.mensaje());
    }

    @Test
    void productoVacioONuloEsInvalido() {
        assertThrows(DatosInvalidosException.class, () -> servicio.promedio("   "));
        assertThrows(DatosInvalidosException.class, () -> servicio.promedio(null));
    }
}
