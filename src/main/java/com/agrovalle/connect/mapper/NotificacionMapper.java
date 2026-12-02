package com.agrovalle.connect.mapper;

import com.agrovalle.connect.dto.NotificacionResponse;
import com.agrovalle.connect.model.Notificacion;
import org.springframework.stereotype.Component;

/**
 * Convierte una notificación en la respuesta de la API.
 */
@Component
public class NotificacionMapper {

    /**
     * Arma la respuesta de una notificación.
     *
     * @param notificacion notificación guardada
     * @return la respuesta
     */
    public NotificacionResponse aRespuesta(Notificacion notificacion) {
        return new NotificacionResponse(notificacion.getId(), notificacion.getTipo(), notificacion.getMensaje(),
                notificacion.getOrdenId(), notificacion.isLeida(), notificacion.getCreadaEn());
    }
}
