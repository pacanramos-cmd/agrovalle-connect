package com.agrovalle.connect.controller;

import com.agrovalle.connect.dto.CompradorResponse;
import com.agrovalle.connect.dto.RegistroCompradorRequest;
import com.agrovalle.connect.service.CompradorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Registro público de compradores ({@code POST /api/v1/auth/register-comprador}). Un comprador necesita su
 * cuenta para crear órdenes de compra (HU-08).
 */
@RestController
@RequestMapping("/api/v1/auth")
public class CompradorController {

    private final CompradorService compradorService;

    /**
     * Crea el controlador.
     *
     * @param compradorService servicio de registro de compradores
     */
    public CompradorController(CompradorService compradorService) {
        this.compradorService = compradorService;
    }

    /**
     * Registra un comprador nuevo.
     *
     * @param solicitud datos del comprador validados por Bean Validation
     * @return los datos públicos del comprador, con código 201
     */
    @PostMapping("/register-comprador")
    @ResponseStatus(HttpStatus.CREATED)
    public CompradorResponse registrar(@RequestBody @Valid RegistroCompradorRequest solicitud) {
        return compradorService.registrar(solicitud);
    }
}
