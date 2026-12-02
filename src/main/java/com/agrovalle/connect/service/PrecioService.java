package com.agrovalle.connect.service;

import com.agrovalle.connect.dto.PrecioPromedioResponse;
import com.agrovalle.connect.exception.DatosInvalidosException;
import com.agrovalle.connect.model.EstadoOrden;
import com.agrovalle.connect.repository.OrdenItemRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Precio promedio regional de un producto (HU-03): media aritmética de los precios unitarios de las
 * transacciones de las últimas 24 horas, sin contar las órdenes canceladas.
 */
@Service
public class PrecioService {

    /** Horas hacia atrás que cubre el promedio. */
    public static final int VENTANA_HORAS = 24;

    private static final int ESCALA = 2;
    private static final String MONEDA = "COP";
    private static final String SIN_DATOS = "No existen datos suficientes para calcular el promedio";

    private final OrdenItemRepository ordenItemRepository;
    private final Clock reloj;

    /**
     * Crea el servicio.
     *
     * @param ordenItemRepository acceso a las líneas de orden
     * @param reloj fuente de la hora actual, reemplazable en las pruebas
     */
    public PrecioService(OrdenItemRepository ordenItemRepository, Clock reloj) {
        this.ordenItemRepository = ordenItemRepository;
        this.reloj = reloj;
    }

    /**
     * Calcula el precio promedio de un tipo de producto.
     *
     * @param producto nombre del tipo de producto, sin importar mayúsculas
     * @return el promedio en COP con dos decimales, o un mensaje si no hay transacciones recientes
     * @throws DatosInvalidosException si el nombre del producto está vacío
     */
    @Transactional(readOnly = true)
    public PrecioPromedioResponse promedio(String producto) {
        if (producto == null || producto.isBlank()) {
            throw new DatosInvalidosException("El producto es obligatorio");
        }
        String tipo = producto.trim();
        Instant desde = Instant.now(reloj).minus(Duration.ofHours(VENTANA_HORAS));
        List<BigDecimal> precios = ordenItemRepository.preciosDesde(tipo, desde, EstadoOrden.CANCELADA.name());
        if (precios.isEmpty()) {
            return new PrecioPromedioResponse(tipo, null, MONEDA, 0, VENTANA_HORAS, SIN_DATOS);
        }
        BigDecimal suma = precios.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal promedio = suma.divide(BigDecimal.valueOf(precios.size()), ESCALA, RoundingMode.HALF_UP);
        return new PrecioPromedioResponse(tipo, promedio, MONEDA, precios.size(), VENTANA_HORAS, null);
    }
}
