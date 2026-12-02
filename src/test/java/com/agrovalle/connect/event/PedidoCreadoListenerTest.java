package com.agrovalle.connect.event;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.agrovalle.connect.service.NotificacionService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Prueba del observador del evento de creación de órdenes: delega en el servicio de notificaciones.
 */
class PedidoCreadoListenerTest {

    @Test
    void alCrearUnPedidoRegistraLaNotificacionDelAgricultor() {
        NotificacionService servicio = mock(NotificacionService.class);
        PedidoCreadoListener observador = new PedidoCreadoListener(servicio);
        PedidoCreadoEvent evento = new PedidoCreadoEvent(99L, 5L, 7L, new BigDecimal("35000"));

        observador.alCrearPedido(evento);

        verify(servicio).registrarNuevaOrden(evento);
    }
}
