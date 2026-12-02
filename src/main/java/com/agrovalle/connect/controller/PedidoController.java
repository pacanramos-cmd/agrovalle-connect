package com.agrovalle.connect.controller;

import com.agrovalle.connect.dto.PedidoRequest;
import com.agrovalle.connect.dto.PedidoResponse;
import com.agrovalle.connect.service.PedidoService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Capa de presentación de las órdenes de compra (HU-08). Solo valida la entrada y delega en
 * {@link PedidoService}; la autenticación y el rol COMPRADOR los resuelve Spring Security antes de llegar aquí.
 */
@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    /**
     * Crea el controlador.
     *
     * @param pedidoService servicio de órdenes
     */
    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /**
     * Crea una orden de compra del comprador autenticado.
     *
     * @param usuario usuario autenticado; su nombre es el identificador tomado del token JWT
     * @param solicitud productos y cantidades solicitados
     * @return la orden creada, con código 201
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(Principal usuario, @RequestBody @Valid PedidoRequest solicitud) {
        return pedidoService.crear(Long.valueOf(usuario.getName()), solicitud);
    }
}
