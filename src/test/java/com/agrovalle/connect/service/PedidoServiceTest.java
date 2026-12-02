package com.agrovalle.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.agrovalle.connect.model.Categoria;
import com.agrovalle.connect.model.Comprador;
import com.agrovalle.connect.model.Municipio;
import com.agrovalle.connect.model.OrdenCompra;
import com.agrovalle.connect.model.Producto;
import com.agrovalle.connect.model.Rol;
import com.agrovalle.connect.model.TipoProducto;
import com.agrovalle.connect.model.Usuario;
import com.agrovalle.connect.repository.CompradorRepository;
import com.agrovalle.connect.repository.OrdenCompraRepository;
import com.agrovalle.connect.repository.OrdenItemRepository;
import com.agrovalle.connect.repository.ProductoRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Pruebas unitarias de las reglas de la creación de órdenes (HU-08), con los repositorios simulados.
 */
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    private static final Instant AHORA = Instant.parse("2026-12-02T15:00:00Z");

    @Mock
    private CompradorRepository compradorRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private OrdenCompraRepository ordenCompraRepository;

    @Mock
    private OrdenItemRepository ordenItemRepository;

    @Mock
    private ApplicationEventPublisher publicador;

    private PedidoService servicio;
    private Comprador comprador;
    private Agricultor agricultor;
    private TipoProducto mango;

    @BeforeEach
    void prepararServicioYDatos() {
        servicio = new PedidoService(compradorRepository, productoRepository, ordenCompraRepository,
                ordenItemRepository, new PedidoMapper(), publicador,
                Clock.fixed(AHORA, ZoneId.of("America/Bogota")));
        Municipio cali = new Municipio("Cali");
        comprador = new Comprador(new Usuario("Luis Gomez", "luis@correo.com", "hash", new Rol("COMPRADOR")), cali,
                "Calle 5 # 10-20");
        ReflectionTestUtils.setField(comprador, "id", 5L);
        agricultor = agricultorConId(7L);
        mango = new TipoProducto("Mango", new Categoria("Frutas"));
    }

    private Agricultor agricultorConId(Long id) {
        Agricultor nuevo = new Agricultor(
                new Usuario("Pedro Perez", "pedro" + id + "@correo.com", "hash", new Rol("AGRICULTOR")),
                "113045678" + id, new Municipio("Dagua"));
        ReflectionTestUtils.setField(nuevo, "id", id);
        return nuevo;
    }

    private Producto producto(Long id, Agricultor dueno, String cantidad) {
        Producto nuevo = new Producto(dueno, mango, new BigDecimal(cantidad), "KG", new BigDecimal("3500"),
                LocalDate.of(2026, 12, 10));
        ReflectionTestUtils.setField(nuevo, "id", id);
        return nuevo;
    }

    private PedidoRequest pedido(PedidoItemRequest... lineas) {
        return new PedidoRequest(List.of(lineas));
    }

    private PedidoItemRequest linea(Long productoId, String cantidad) {
        return new PedidoItemRequest(productoId, new BigDecimal(cantidad));
    }

    @Test
    void creaLaOrdenPendienteCalculaElTotalYPublicaElEvento() {
        when(compradorRepository.findById(5L)).thenReturn(Optional.of(comprador));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto(10L, agricultor, "100")));
        when(ordenCompraRepository.save(any(OrdenCompra.class))).thenAnswer(llamada -> {
            OrdenCompra orden = llamada.getArgument(0);
            ReflectionTestUtils.setField(orden, "id", 99L);
            return orden;
        });

        PedidoResponse respuesta = servicio.crear(5L, pedido(linea(10L, "10")));

        assertEquals(99L, respuesta.id());
        assertEquals("PENDIENTE", respuesta.estado());
        assertEquals(7L, respuesta.agricultorId());
        assertEquals(AHORA, respuesta.creadoEn());
        assertEquals(1, respuesta.items().size());
        assertEquals("Mango", respuesta.items().get(0).tipo());
        assertEquals(0, new BigDecimal("35000").compareTo(respuesta.total()));
        verify(ordenItemRepository).saveAll(anyList());
        ArgumentCaptor<PedidoCreadoEvent> evento = ArgumentCaptor.forClass(PedidoCreadoEvent.class);
        verify(publicador).publishEvent(evento.capture());
        assertEquals(99L, evento.getValue().ordenId());
        assertEquals(5L, evento.getValue().compradorId());
        assertEquals(7L, evento.getValue().agricultorId());
        assertEquals(0, new BigDecimal("35000").compareTo(evento.getValue().total()));
    }

    @Test
    void sumaLosSubtotalesDeVariasLineasDelMismoAgricultor() {
        when(compradorRepository.findById(5L)).thenReturn(Optional.of(comprador));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto(10L, agricultor, "100")));
        when(productoRepository.findById(11L)).thenReturn(Optional.of(producto(11L, agricultor, "50")));
        when(ordenCompraRepository.save(any(OrdenCompra.class))).thenAnswer(llamada -> llamada.getArgument(0));

        PedidoResponse respuesta = servicio.crear(5L, pedido(linea(10L, "10"), linea(11L, "2")));

        assertEquals(2, respuesta.items().size());
        assertEquals(0, new BigDecimal("42000").compareTo(respuesta.total()));
    }

    @Test
    void usuarioQueNoEsCompradorRecibeAccesoDenegado() {
        when(compradorRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(AccesoDenegadoException.class, () -> servicio.crear(5L, pedido(linea(10L, "1"))));

        verify(ordenCompraRepository, never()).save(any());
    }

    @Test
    void ordenSinLineasEsInvalida() {
        when(compradorRepository.findById(5L)).thenReturn(Optional.of(comprador));

        assertThrows(DatosInvalidosException.class, () -> servicio.crear(5L, new PedidoRequest(List.of())));

        verify(ordenCompraRepository, never()).save(any());
    }

    @Test
    void productoInexistenteLanzaProductoNoEncontrado() {
        when(compradorRepository.findById(5L)).thenReturn(Optional.of(comprador));
        when(productoRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ProductoNoEncontradoException.class, () -> servicio.crear(5L, pedido(linea(10L, "1"))));

        verify(ordenCompraRepository, never()).save(any());
    }

    @Test
    void productoInactivoLanzaProductoNoEncontrado() {
        Producto inactivo = producto(10L, agricultor, "100");
        ReflectionTestUtils.setField(inactivo, "activo", false);
        when(compradorRepository.findById(5L)).thenReturn(Optional.of(comprador));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(inactivo));

        assertThrows(ProductoNoEncontradoException.class, () -> servicio.crear(5L, pedido(linea(10L, "1"))));
    }

    @Test
    void cantidadSuperiorALaDisponibleNoCreaLaOrden() {
        when(compradorRepository.findById(5L)).thenReturn(Optional.of(comprador));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto(10L, agricultor, "100")));

        assertThrows(InventarioInsuficienteException.class,
                () -> servicio.crear(5L, pedido(linea(10L, "100.01"))));

        verify(ordenCompraRepository, never()).save(any());
        verify(publicador, never()).publishEvent(any(Object.class));
    }

    @Test
    void cantidadIgualALaDisponibleSeAcepta() {
        when(compradorRepository.findById(5L)).thenReturn(Optional.of(comprador));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto(10L, agricultor, "100")));
        when(ordenCompraRepository.save(any(OrdenCompra.class))).thenAnswer(llamada -> llamada.getArgument(0));

        PedidoResponse respuesta = servicio.crear(5L, pedido(linea(10L, "100")));

        assertEquals("PENDIENTE", respuesta.estado());
    }

    @Test
    void productoRepetidoEnLaOrdenEsInvalido() {
        when(compradorRepository.findById(5L)).thenReturn(Optional.of(comprador));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto(10L, agricultor, "100")));

        assertThrows(DatosInvalidosException.class,
                () -> servicio.crear(5L, pedido(linea(10L, "1"), linea(10L, "2"))));

        verify(ordenCompraRepository, never()).save(any());
    }

    @Test
    void productosDeDistintosAgricultoresSonInvalidos() {
        when(compradorRepository.findById(5L)).thenReturn(Optional.of(comprador));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto(10L, agricultor, "100")));
        when(productoRepository.findById(11L)).thenReturn(Optional.of(producto(11L, agricultorConId(8L), "100")));

        assertThrows(DatosInvalidosException.class,
                () -> servicio.crear(5L, pedido(linea(10L, "1"), linea(11L, "1"))));

        verify(ordenCompraRepository, never()).save(any());
    }
}
