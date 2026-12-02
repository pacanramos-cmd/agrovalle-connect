package com.agrovalle.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.dto.NotificacionResponse;
import com.agrovalle.connect.event.PedidoCreadoEvent;
import com.agrovalle.connect.mapper.NotificacionMapper;
import com.agrovalle.connect.model.Notificacion;
import com.agrovalle.connect.model.TipoNotificacion;
import com.agrovalle.connect.repository.NotificacionRepository;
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
 * Pruebas unitarias del registro y la consulta de notificaciones (HU-12).
 */
@ExtendWith(MockitoExtension.class)
class NotificacionServiceTest {

    private static final Instant AHORA = Instant.parse("2026-12-02T15:00:00Z");

    @Mock
    private NotificacionRepository notificacionRepository;

    private NotificacionService servicio;

    @BeforeEach
    void crearServicio() {
        servicio = new NotificacionService(notificacionRepository, new NotificacionMapper(),
                Clock.fixed(AHORA, ZoneId.of("America/Bogota")));
    }

    @Test
    void guardaElAvisoDeNuevaOrdenParaElAgricultor() {
        servicio.registrarNuevaOrden(new PedidoCreadoEvent(99L, 5L, 7L, new BigDecimal("35000")));

        ArgumentCaptor<Notificacion> guardada = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionRepository).save(guardada.capture());
        Notificacion notificacion = guardada.getValue();
        assertEquals(7L, notificacion.getUsuarioId());
        assertEquals(99L, notificacion.getOrdenId());
        assertEquals(TipoNotificacion.NUEVA_ORDEN.name(), notificacion.getTipo());
        assertTrue(notificacion.getMensaje().contains("#99"));
        assertTrue(notificacion.getMensaje().contains("35000"));
        assertFalse(notificacion.isLeida());
        assertEquals(AHORA, notificacion.getCreadaEn());
    }

    @Test
    void listaLasNotificacionesDelUsuarioComoRespuestas() {
        Notificacion guardada = new Notificacion(7L, 99L, TipoNotificacion.NUEVA_ORDEN, "Nueva orden #99", AHORA);
        when(notificacionRepository.findByUsuarioIdOrderByCreadaEnDescIdDesc(7L)).thenReturn(List.of(guardada));

        List<NotificacionResponse> respuestas = servicio.listar(7L);

        assertEquals(1, respuestas.size());
        assertEquals("NUEVA_ORDEN", respuestas.get(0).tipo());
        assertEquals(99L, respuestas.get(0).ordenId());
        assertFalse(respuestas.get(0).leida());
    }
}
