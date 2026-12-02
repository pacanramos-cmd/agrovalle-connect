package com.agrovalle.connect.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.connect.model.Agricultor;
import com.agrovalle.connect.model.Categoria;
import com.agrovalle.connect.model.Municipio;
import com.agrovalle.connect.model.Producto;
import com.agrovalle.connect.model.Rol;
import com.agrovalle.connect.model.TipoProducto;
import com.agrovalle.connect.model.Usuario;
import com.agrovalle.connect.repository.AgricultorRepository;
import com.agrovalle.connect.repository.CategoriaRepository;
import com.agrovalle.connect.repository.MunicipioRepository;
import com.agrovalle.connect.repository.ProductoRepository;
import com.agrovalle.connect.repository.RolRepository;
import com.agrovalle.connect.repository.TipoProductoRepository;
import com.agrovalle.connect.repository.UsuarioRepository;
import com.agrovalle.connect.security.JwtService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Prueba de integración del flujo de la demo de punta a punta: registro de comprador, inicio de sesión, orden de
 * compra (HU-08), notificación al agricultor por el Observer (HU-12) y precio promedio (HU-03), con la cadena real
 * de Spring Security, el filtro JWT y la base de pruebas H2.
 */
@SpringBootTest
@Transactional
class FlujoDemoIntegracionTest {

    private static final String REGISTRO_COMPRADOR = """
            {"nombre":"Luis Gomez","ubicacion_valle":"Cali","direccion_entrega":"Calle 5 # 10-20",
             "correo":"luis@correo.com","contrasena":"clave12345"}""";
    private static final String LOGIN_COMPRADOR = """
            {"correo":"luis@correo.com","contrasena":"clave12345"}""";
    private static final Pattern TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private RolRepository rolRepository;
    @Autowired
    private MunicipioRepository municipioRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private AgricultorRepository agricultorRepository;
    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private TipoProductoRepository tipoProductoRepository;
    @Autowired
    private ProductoRepository productoRepository;

    private MockMvc mockMvc;
    private String tokenAgricultor;
    private Long productoId;

    @BeforeEach
    void prepararDatos() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        Rol rolAgricultor = rolRepository.save(new Rol("AGRICULTOR"));
        rolRepository.save(new Rol("COMPRADOR"));
        Municipio dagua = municipioRepository.save(new Municipio("Dagua"));
        municipioRepository.save(new Municipio("Cali"));
        Usuario usuario = usuarioRepository.save(
                new Usuario("Pedro Perez", "pedro@correo.com", "hash", rolAgricultor));
        Agricultor agricultor = agricultorRepository.save(new Agricultor(usuario, "1130456789", dagua));
        Categoria frutas = categoriaRepository.save(new Categoria("Frutas"));
        TipoProducto mango = tipoProductoRepository.save(new TipoProducto("Mango", frutas));
        productoId = productoRepository.save(new Producto(agricultor, mango, new BigDecimal("100"), "KG",
                new BigDecimal("3500"), LocalDate.now().plusDays(5))).getId();
        tokenAgricultor = jwtService.generarToken(agricultor.getId(), "AGRICULTOR");
    }

    private String registrarYEntrarComoComprador() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register-comprador")
                .contentType(MediaType.APPLICATION_JSON).content(REGISTRO_COMPRADOR))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ubicacion_valle").value("Cali"));
        String login = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content(LOGIN_COMPRADOR))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Matcher coincidencia = TOKEN.matcher(login);
        assertTrue(coincidencia.find(), "La respuesta de login debe traer el token");
        return coincidencia.group(1);
    }

    private ResultActions crearPedido(String token, String cantidad) throws Exception {
        var solicitud = post("/api/v1/pedidos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"items\":[{\"producto_id\":" + productoId + ",\"cantidad\":" + cantidad + "}]}");
        if (token != null) {
            solicitud.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return mockMvc.perform(solicitud);
    }

    @Test
    void flujoCompletoCompradorOrdenaYElAgricultorEsNotificado() throws Exception {
        String tokenComprador = registrarYEntrarComoComprador();

        crearPedido(tokenComprador, "10")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.items[0].tipo").value("Mango"))
                .andExpect(jsonPath("$.total").value(35000));

        mockMvc.perform(get("/api/v1/notificaciones")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAgricultor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("NUEVA_ORDEN"))
                .andExpect(jsonPath("$[0].orden_id").isNumber())
                .andExpect(jsonPath("$[0].leida").value(false));

        mockMvc.perform(get("/api/v1/precios/promedio").param("producto", "mango"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacciones").value(1))
                .andExpect(jsonPath("$.precio_promedio").value(3500.0))
                .andExpect(jsonPath("$.moneda").value("COP"));
    }

    @Test
    void cantidadSuperiorAlStockResponde400YNoNotifica() throws Exception {
        String tokenComprador = registrarYEntrarComoComprador();

        crearPedido(tokenComprador, "1000").andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/notificaciones")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAgricultor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void crearPedidoSinTokenResponde401() throws Exception {
        crearPedido(null, "1").andExpect(status().isUnauthorized());
    }

    @Test
    void unAgricultorNoPuedeCrearPedidosResponde403() throws Exception {
        crearPedido(tokenAgricultor, "1").andExpect(status().isForbidden());
    }

    @Test
    void unCompradorNoPuedeVerNotificacionesDeAgricultorResponde403() throws Exception {
        String tokenComprador = registrarYEntrarComoComprador();

        mockMvc.perform(get("/api/v1/notificaciones")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenComprador))
                .andExpect(status().isForbidden());
    }

    @Test
    void consultarNotificacionesSinTokenResponde401() throws Exception {
        mockMvc.perform(get("/api/v1/notificaciones")).andExpect(status().isUnauthorized());
    }

    @Test
    void precioPromedioSinTransaccionesResponde200ConMensaje() throws Exception {
        mockMvc.perform(get("/api/v1/precios/promedio").param("producto", "Aguacate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio_promedio").doesNotExist())
                .andExpect(jsonPath("$.transacciones").value(0))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void elEstadoDelServicioEsPublicoYResponde200() throws Exception {
        mockMvc.perform(get("/api/v1/estado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("UP"));
    }
}
