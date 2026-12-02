package com.agrovalle.connect.controller;

import com.agrovalle.connect.dto.NotificacionResponse;
import com.agrovalle.connect.service.NotificacionService;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Capa de presentación de las notificaciones del agricultor (HU-12). El rol AGRICULTOR lo exige Spring
 * Security antes de llegar aquí.
 */
@RestController
@RequestMapping("/api/v1/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    /**
     * Crea el controlador.
     *
     * @param notificacionService servicio de notificaciones
     */
    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    /**
     * Lista las notificaciones del usuario autenticado.
     *
     * @param usuario usuario autenticado; su nombre es el identificador tomado del token JWT
     * @return arreglo JSON de notificaciones, vacío si no tiene
     */
    @GetMapping
    public List<NotificacionResponse> listar(Principal usuario) {
        return notificacionService.listar(Long.valueOf(usuario.getName()));
    }
}
