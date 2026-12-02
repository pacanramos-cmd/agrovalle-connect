package com.agrovalle.connect.controller;

import com.agrovalle.connect.dto.PrecioPromedioResponse;
import com.agrovalle.connect.service.PrecioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Capa de presentación de los precios regionales (HU-03). La consulta es pública.
 */
@RestController
@RequestMapping("/api/v1/precios")
public class PrecioController {

    private final PrecioService precioService;

    /**
     * Crea el controlador.
     *
     * @param precioService servicio de precios
     */
    public PrecioController(PrecioService precioService) {
        this.precioService = precioService;
    }

    /**
     * Consulta el precio promedio regional de un producto.
     *
     * @param producto tipo de producto, por ejemplo {@code Café}
     * @return el promedio en COP, o un mensaje si no hay transacciones recientes
     */
    @GetMapping("/promedio")
    public PrecioPromedioResponse promedio(@RequestParam(name = "producto") String producto) {
        return precioService.promedio(producto);
    }
}
