package com.agrovalle.connect.event;

import com.agrovalle.connect.service.NotificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observador del evento {@link PedidoCreadoEvent}: avisa al agricultor de la nueva orden. Se ejecuta dentro de
 * la misma transacción que creó la orden, así que la orden y su notificación se guardan juntas o ninguna.
 * {@code PedidoService} no conoce a quien reacciona al evento.
 */
@Component
public class PedidoCreadoListener {

    private static final Logger REGISTRO = LoggerFactory.getLogger(PedidoCreadoListener.class);

    private final NotificacionService notificacionService;

    /**
     * Crea el observador.
     *
     * @param notificacionService servicio que registra las notificaciones
     */
    public PedidoCreadoListener(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    /**
     * Registra la notificación de nueva orden para el agricultor.
     *
     * @param evento datos de la orden creada
     */
    @EventListener
    public void alCrearPedido(PedidoCreadoEvent evento) {
        REGISTRO.info("Orden {} creada por el comprador {} para el agricultor {}", evento.ordenId(),
                evento.compradorId(), evento.agricultorId());
        notificacionService.registrarNuevaOrden(evento);
    }
}
