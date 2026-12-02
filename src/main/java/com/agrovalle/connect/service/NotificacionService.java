package com.agrovalle.connect.service;

import com.agrovalle.connect.dto.NotificacionResponse;
import com.agrovalle.connect.event.PedidoCreadoEvent;
import com.agrovalle.connect.mapper.NotificacionMapper;
import com.agrovalle.connect.model.Notificacion;
import com.agrovalle.connect.model.TipoNotificacion;
import com.agrovalle.connect.repository.NotificacionRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registro y consulta de las notificaciones de los usuarios (HU-12).
 */
@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final NotificacionMapper mapper;
    private final Clock reloj;

    /**
     * Crea el servicio.
     *
     * @param notificacionRepository acceso a notificaciones
     * @param mapper conversor a la respuesta de la API
     * @param reloj fuente de la hora actual, reemplazable en las pruebas
     */
    public NotificacionService(NotificacionRepository notificacionRepository, NotificacionMapper mapper,
            Clock reloj) {
        this.notificacionRepository = notificacionRepository;
        this.mapper = mapper;
        this.reloj = reloj;
    }

    /**
     * Guarda el aviso de nueva orden para el agricultor que debe atenderla.
     *
     * @param evento datos de la orden creada
     */
    @Transactional
    public void registrarNuevaOrden(PedidoCreadoEvent evento) {
        String mensaje = "Nueva orden #" + evento.ordenId() + " por un total de $"
                + evento.total().toPlainString() + " COP";
        notificacionRepository.save(new Notificacion(evento.agricultorId(), evento.ordenId(),
                TipoNotificacion.NUEVA_ORDEN, mensaje, Instant.now(reloj)));
    }

    /**
     * Lista las notificaciones del usuario autenticado, las más recientes primero.
     *
     * @param usuarioId identificador del usuario autenticado
     * @return las notificaciones, lista vacía si no tiene
     */
    @Transactional(readOnly = true)
    public List<NotificacionResponse> listar(Long usuarioId) {
        return notificacionRepository.findByUsuarioIdOrderByCreadaEnDescIdDesc(usuarioId).stream()
                .map(mapper::aRespuesta)
                .toList();
    }
}
