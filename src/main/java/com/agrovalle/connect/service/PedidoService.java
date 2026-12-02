package com.agrovalle.connect.service;

import com.agrovalle.connect.dto.PedidoItemRequest;
import com.agrovalle.connect.dto.PedidoRequest;
import com.agrovalle.connect.dto.PedidoResponse;
import com.agrovalle.connect.event.PedidoCreadoEvent;
import com.agrovalle.connect.exception.AccesoDenegadoException;
import com.agrovalle.connect.exception.DatosInvalidosException;
import com.agrovalle.connect.exception.InventarioInsuficienteException;
import com.agrovalle.connect.exception.ProductoNoEncontradoException;
import com.agrovalle.connect.mapper.PedidoMapper;
import com.agrovalle.connect.model.Agricultor;
import com.agrovalle.connect.model.Comprador;
import com.agrovalle.connect.model.OrdenCompra;
import com.agrovalle.connect.model.OrdenItem;
import com.agrovalle.connect.model.Producto;
import com.agrovalle.connect.repository.CompradorRepository;
import com.agrovalle.connect.repository.OrdenCompraRepository;
import com.agrovalle.connect.repository.OrdenItemRepository;
import com.agrovalle.connect.repository.ProductoRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de la creación de órdenes de compra (HU-08): valida la disponibilidad, guarda la orden con
 * sus líneas y publica un evento para que otros módulos reaccionen (notificación del agricultor, HU-12).
 */
@Service
public class PedidoService {

    private final CompradorRepository compradorRepository;
    private final ProductoRepository productoRepository;
    private final OrdenCompraRepository ordenCompraRepository;
    private final OrdenItemRepository ordenItemRepository;
    private final PedidoMapper mapper;
    private final ApplicationEventPublisher publicador;
    private final Clock reloj;

    /**
     * Crea el servicio con sus dependencias, todas inyectadas por constructor.
     *
     * @param compradorRepository acceso a compradores
     * @param productoRepository acceso a productos
     * @param ordenCompraRepository acceso a órdenes
     * @param ordenItemRepository acceso a líneas de orden
     * @param mapper conversor a la respuesta de la API
     * @param publicador publicador de eventos de dominio
     * @param reloj fuente de la hora actual, reemplazable en las pruebas
     */
    public PedidoService(CompradorRepository compradorRepository, ProductoRepository productoRepository,
            OrdenCompraRepository ordenCompraRepository, OrdenItemRepository ordenItemRepository,
            PedidoMapper mapper, ApplicationEventPublisher publicador, Clock reloj) {
        this.compradorRepository = compradorRepository;
        this.productoRepository = productoRepository;
        this.ordenCompraRepository = ordenCompraRepository;
        this.ordenItemRepository = ordenItemRepository;
        this.mapper = mapper;
        this.publicador = publicador;
        this.reloj = reloj;
    }

    /**
     * Crea una orden pendiente para el comprador autenticado y publica {@link PedidoCreadoEvent}.
     *
     * @param usuarioId identificador del usuario autenticado
     * @param solicitud productos y cantidades ya validados por la capa de presentación
     * @return la orden creada, con su identificador único
     * @throws AccesoDenegadoException si el usuario no es comprador
     * @throws ProductoNoEncontradoException si algún producto no existe o no está activo
     * @throws DatosInvalidosException si hay productos repetidos o de distintos agricultores
     * @throws InventarioInsuficienteException si se pide más de lo disponible
     */
    @Transactional
    public PedidoResponse crear(Long usuarioId, PedidoRequest solicitud) {
        Comprador comprador = compradorRepository.findById(usuarioId)
                .orElseThrow(() -> new AccesoDenegadoException("Solo los compradores pueden crear órdenes"));

        if (solicitud.items() == null || solicitud.items().isEmpty()) {
            throw new DatosInvalidosException("La orden debe incluir al menos un producto");
        }

        List<Producto> productos = new ArrayList<>();
        Set<Long> repetidos = new HashSet<>();
        for (PedidoItemRequest linea : solicitud.items()) {
            if (!repetidos.add(linea.productoId())) {
                throw new DatosInvalidosException("El producto " + linea.productoId() + " está repetido en la orden");
            }
            Producto producto = productoRepository.findById(linea.productoId())
                    .filter(Producto::isActivo)
                    .orElseThrow(() -> new ProductoNoEncontradoException(linea.productoId()));
            if (linea.cantidad().compareTo(producto.getCantidadDisponible()) > 0) {
                throw new InventarioInsuficienteException("La cantidad pedida del producto " + producto.getId()
                        + " supera la disponible (" + producto.getCantidadDisponible().toPlainString() + ")");
            }
            productos.add(producto);
        }

        Agricultor agricultor = productos.get(0).getAgricultor();
        for (Producto producto : productos) {
            if (!agricultor.getId().equals(producto.getAgricultor().getId())) {
                throw new DatosInvalidosException("Todos los productos de una orden deben ser del mismo agricultor");
            }
        }

        OrdenCompra orden = ordenCompraRepository.save(new OrdenCompra(comprador, agricultor, Instant.now(reloj)));
        List<OrdenItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < productos.size(); i++) {
            Producto producto = productos.get(i);
            OrdenItem item = new OrdenItem(orden, producto, solicitud.items().get(i).cantidad(),
                    producto.getPrecioUnitario());
            items.add(item);
            total = total.add(item.getSubtotal());
        }
        ordenItemRepository.saveAll(items);

        publicador.publishEvent(new PedidoCreadoEvent(orden.getId(), comprador.getId(), agricultor.getId(), total));
        return mapper.aRespuesta(orden, items, total);
    }
}
