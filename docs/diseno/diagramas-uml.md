# Diagramas UML en Mermaid — AgroValle Connect

Siete diagramas UML escritos en Mermaid.js (se renderizan directamente en GitHub): cinco de secuencia, que reemplazan a
los PNG `diagrama-secuencia*.png`, y dos de colaboración. Mermaid no tiene un tipo nativo de diagrama de comunicación
UML; los de colaboración se dibujan como grafo de objetos con los mensajes numerados en su orden de ejecución.

Estado: los diagramas 1, 2 (HU-02 y HU-04), 3 (HU-03 y HU-04), 4 (solo HU-08) y 5 (solo HU-12) y los dos de colaboración
describen código ya implementado y probado. Lo demás (HU-05 a HU-07, HU-09 a HU-11, HU-14 y HU-15) es diseño del backlog
todavía sin implementar y está marcado con «(diseño)».

## 1. Secuencia — Registro e inicio de sesión (HU-01 y HU-13)

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant C as AuthController
    participant S as AgricultorService / AuthService
    participant R as Repositorios JPA
    participant DB as PostgreSQL

    rect rgb(240, 244, 250)
    Note over U,DB: HU-01 · POST /api/v1/auth/register
    U->>C: RegistroAgricultorRequest
    C->>C: @Valid valida los campos
    C->>S: registrar(solicitud)
    S->>R: existsByCedula / existsByCorreo
    R->>DB: SELECT agricultor, usuario
    DB-->>R: sin coincidencias
    R-->>S: false
    S->>R: findByNombreIgnoreCase(municipio) / findByNombre("AGRICULTOR")
    R->>DB: SELECT municipio, rol
    DB-->>S: municipio, rol
    S->>S: BCrypt cifra la contraseña
    S->>R: save(usuario) y save(agricultor)
    R->>DB: INSERT usuario, agricultor
    S-->>C: AgricultorResponse
    C-->>U: 201 Created
    alt datos inválidos
        C-->>U: 400 Bad Request
    else cédula o correo ya registrados
        S-->>C: RecursoDuplicadoException
        C-->>U: 409 Conflict
    else municipio fuera del catálogo del Valle
        S-->>C: MunicipioNoEncontradoException
        C-->>U: 400 Bad Request
    end
    end

    rect rgb(240, 244, 250)
    Note over U,DB: HU-13 · POST /api/v1/auth/login
    U->>C: LoginRequest
    C->>C: @Valid valida los campos
    C->>S: login(solicitud)
    S->>R: findByCorreo(correo)
    R->>DB: SELECT usuario JOIN rol
    DB-->>S: usuario
    S->>S: BCrypt compara la contraseña
    S->>S: JwtService firma el token HS256 (id, rol, expiración)
    S-->>C: LoginResponse(token)
    C-->>U: 200 OK
    alt correo inexistente o contraseña incorrecta
        S-->>C: CredencialesInvalidasException
        C-->>U: 401 Unauthorized (mensaje genérico)
    end
    end
```

## 2. Secuencia — Oferta del agricultor (HU-02; HU-06 y HU-07 en diseño)

```mermaid
sequenceDiagram
    autonumber
    actor A as Agricultor
    participant F as JwtAuthenticationFilter
    participant C as ProductoController
    participant S as ProductoService
    participant SC as SelectorComision (Strategy)
    participant E as ApplicationEventPublisher
    participant L as ProductoPublicadoListener
    participant R as Repositorios JPA
    participant DB as PostgreSQL

    rect rgb(240, 244, 250)
    Note over A,DB: HU-02 · POST /api/v1/productos
    A->>F: ProductoRequest + Bearer JWT
    F->>F: valida token y rol AGRICULTOR
    F->>C: publicar(principal, solicitud)
    C->>C: @Valid valida los campos
    C->>S: publicar(usuarioId, solicitud)
    S->>R: findById(agricultor) / findByNombreIgnoreCase(tipo)
    R->>DB: SELECT agricultor, tipo_producto
    DB-->>S: agricultor, tipo
    S->>S: valida fecha de cosecha (Clock) ≥ hoy
    S->>R: save(producto)
    R->>DB: INSERT producto
    S->>E: publishEvent(ProductoPublicadoEvent)
    E->>L: alPublicarProducto(evento) registra la trazabilidad
    S->>SC: calcular(municipio, valorVenta)
    SC-->>S: comisión estimada
    S-->>C: ProductoResponse
    C-->>A: 201 Created
    alt sin token o rol no permitido
        F-->>A: 401 Unauthorized / 403 Forbidden
    else fecha anterior a hoy o tipo inexistente
        S-->>C: FechaCosechaInvalidaException / TipoProductoNoEncontradoException
        C-->>A: 400 Bad Request
    end
    end

    rect rgb(245, 245, 245)
    Note over A,DB: HU-06 · POST /api/v1/fincas y HU-07 · GET /api/v1/inventario (diseño)
    A->>C: FincaRequest / consulta de inventario + Bearer JWT
    C->>S: FincaService.registrar(...) / consultarInventario(agricultorId)
    S->>R: save(finca) / findByAgricultorIdAndActivoTrue(id)
    R->>DB: INSERT finca / SELECT producto JOIN tipo_producto
    S-->>A: 201 Created / 200 OK con la lista
    end
```

## 3. Secuencia — Consultas de productos y precios (HU-03 y HU-04; HU-15 en diseño)

```mermaid
sequenceDiagram
    autonumber
    actor U as Comprador / Usuario
    participant PC as PrecioController
    participant PS as PrecioService
    participant OR as OrdenItemRepository
    participant C as ProductoController
    participant S as ProductoService
    participant R as ProductoRepository (Specification)
    participant DB as PostgreSQL

    rect rgb(240, 244, 250)
    Note over U,DB: HU-03 · GET /api/v1/precios/promedio?producto=Café
    U->>PC: producto
    PC->>PS: promedio(producto)
    PS->>OR: preciosDesde(tipo, ahora − 24 h, "CANCELADA")
    OR->>DB: SELECT precio_unitario FROM orden_item JOIN orden_compra, producto, tipo_producto
    DB-->>OR: precios de las transacciones
    OR-->>PS: lista de precios
    PS->>PS: media aritmética en BigDecimal, 2 decimales (COP)
    PS-->>PC: PrecioPromedioResponse
    PC-->>U: 200 OK
    alt sin transacciones recientes
        PS-->>PC: PrecioPromedioResponse sin promedio y con mensaje
        PC-->>U: 200 OK con «No existen datos suficientes…»
    else producto en blanco
        PS-->>PC: DatosInvalidosException
        PC-->>U: 400 Bad Request
    end
    end

    rect rgb(240, 244, 250)
    Note over U,DB: HU-04 · GET /api/v1/productos?municipio=Dagua&categoria=Frutas
    U->>C: municipio, categoria
    C->>S: listar(municipio, categoria)
    S->>S: compone activo() y los filtros recibidos
    S->>R: findAll(especificación, orden por creadoEn desc)
    R->>DB: SELECT producto JOIN tipo_producto, categoria, agricultor, municipio WHERE activo
    DB-->>R: filas
    S-->>C: List de ProductoResponse
    C-->>U: 200 OK (lista vacía si no hay coincidencias)
    end

    rect rgb(245, 245, 245)
    Note over U,DB: HU-15 · GET /api/v1/productos?precioMin&precioMax (diseño)
    U->>C: precioMin, precioMax
    C->>C: valida precioMin ≤ precioMax
    C->>S: listar con criterio de rango
    S->>R: findAll(precioEntre(min, max))
    S-->>U: 200 OK / 400 si el rango es inválido
    end
```

## 4. Secuencia — Gestión de pedidos (HU-08 implementada; HU-09 y HU-10 en diseño)

```mermaid
sequenceDiagram
    autonumber
    actor B as Comprador
    participant F as JwtAuthenticationFilter
    participant C as PedidoController
    participant S as PedidoService
    participant E as ApplicationEventPublisher
    participant L as PedidoCreadoListener
    participant N as NotificacionService
    participant R as Repositorios JPA
    participant DB as PostgreSQL

    rect rgb(240, 244, 250)
    Note over B,DB: HU-08 · POST /api/v1/pedidos
    B->>F: PedidoRequest + Bearer JWT
    F->>F: valida token y rol COMPRADOR
    F->>C: crear(principal, solicitud)
    C->>C: @Valid valida los campos
    C->>S: crear(usuarioId, solicitud)
    S->>R: findById(comprador) / findById(producto) por línea
    R->>DB: SELECT comprador, producto
    DB-->>S: comprador, productos activos
    S->>S: valida stock, productos sin repetir y de un solo agricultor
    S->>R: save(orden PENDIENTE) y saveAll(líneas con precio copiado)
    R->>DB: INSERT orden_compra, orden_item
    S->>E: publishEvent(PedidoCreadoEvent)
    E->>L: alCrearPedido(evento)
    L->>N: registrarNuevaOrden(evento)
    N->>R: save(notificación NUEVA_ORDEN)
    R->>DB: INSERT notificacion
    S-->>C: PedidoResponse
    C-->>B: 201 Created
    alt cantidad mayor al inventario o datos inválidos
        S-->>C: InventarioInsuficienteException / DatosInvalidosException
        C-->>B: 400 Bad Request
    else producto inexistente o inactivo
        S-->>C: ProductoNoEncontradoException
        C-->>B: 404 Not Found
    else sin token
        F-->>B: 401 Unauthorized
    else rol distinto de COMPRADOR
        F-->>B: 403 Forbidden
    end
    end

    rect rgb(245, 245, 245)
    Note over B,DB: HU-09 PATCH …/alistamiento y HU-10 PATCH …/despacho · actor Agricultor (diseño)
    B->>C: confirmar alistamiento / programar despacho + Bearer JWT
    C->>S: confirmarAlistamiento(id, agricultorId) / programarDespacho(...)
    S->>S: valida el estado PENDIENTE → ALISTADA → DESPACHO_PROGRAMADO
    S->>R: save(orden) y publica un evento de actualización
    R->>DB: UPDATE orden_compra, INSERT despacho y notificacion
    S-->>B: 200 OK / 404 / 400
    end
```

## 5. Secuencia — Notificaciones, seguimiento e historial (HU-12 implementada; HU-05, HU-11 y HU-14 en diseño)

```mermaid
sequenceDiagram
    autonumber
    actor A as Agricultor
    participant F as JwtAuthenticationFilter
    participant C as NotificacionController
    participant S as NotificacionService
    participant R as NotificacionRepository
    participant DB as PostgreSQL

    rect rgb(240, 244, 250)
    Note over A,DB: HU-12 · GET /api/v1/notificaciones
    A->>F: Bearer JWT
    F->>F: valida token y rol AGRICULTOR
    F->>C: listar(principal)
    C->>S: listar(usuarioId)
    S->>R: findByUsuarioIdOrderByCreadaEnDescIdDesc(usuarioId)
    R->>DB: SELECT notificacion WHERE usuario_id ORDER BY creada_en DESC
    DB-->>R: notificaciones
    R-->>S: lista de Notificacion
    S-->>C: List de NotificacionResponse
    C-->>A: 200 OK
    alt sin notificaciones
        C-->>A: 200 OK con lista vacía
    else sin token
        F-->>A: 401 Unauthorized
    else rol distinto de AGRICULTOR
        F-->>A: 403 Forbidden
    end
    end

    rect rgb(245, 245, 245)
    Note over A,DB: HU-11 seguimiento, HU-14 historial y HU-05 contacto · actor Comprador (diseño)
    A->>C: GET …/pedidos/{id}/seguimiento, GET …/transacciones/historial, POST …/contacto/mensaje
    C->>S: consultarSeguimiento / historial / enviarMensaje
    S->>R: findByIdAndCompradorId / findByCompradorIdOrderByCreadoEnDesc / save(mensaje y notificación CONTACTO)
    R->>DB: SELECT orden_compra LEFT JOIN despacho / INSERT mensaje_contacto, notificacion
    S-->>A: 200 OK / 404 Not Found
    end
```

## 6. Colaboración — Publicar un producto con Strategy y Observer (HU-02)

```mermaid
flowchart LR
    cli(["Agricultor"])
    ctrl["c : ProductoController"]
    srv["s : ProductoService"]
    sel["sel : SelectorComision"]
    est["e : ComisionZonaCercana / Intermedia / Lejana"]
    pub["p : ApplicationEventPublisher"]
    obs["o : ProductoPublicadoListener"]
    repo["r : ProductoRepository"]
    db[("PostgreSQL")]

    cli -- "1: POST /productos (JWT)" --> ctrl
    ctrl -- "2: publicar(usuarioId, solicitud)" --> srv
    srv -- "3: save(producto)" --> repo
    repo -- "4: INSERT producto" --> db
    srv -- "5: publishEvent(ProductoPublicadoEvent)" --> pub
    pub -- "6: alPublicarProducto(evento)" --> obs
    srv -- "7: calcular(municipio, valorVenta)" --> sel
    sel -- "8: aplicaA(municipio) / calcular(valor)" --> est
    srv -. "9: ProductoResponse con comision_estimada" .-> ctrl
    ctrl -. "10: 201 Created" .-> cli
```

## 7. Colaboración — Crear una orden y notificar al agricultor (HU-08 y HU-12)

```mermaid
flowchart LR
    cmp(["Comprador"])
    ctrl["c : PedidoController"]
    srv["s : PedidoService"]
    repoP["rp : ProductoRepository"]
    repoO["ro : OrdenCompraRepository / OrdenItemRepository"]
    pub["p : ApplicationEventPublisher"]
    obs["o : PedidoCreadoListener"]
    notif["n : NotificacionService"]
    repoN["rn : NotificacionRepository"]
    db[("PostgreSQL")]
    agr(["Agricultor"])

    cmp -- "1: POST /pedidos (JWT COMPRADOR)" --> ctrl
    ctrl -- "2: crear(usuarioId, solicitud)" --> srv
    srv -- "3: findById(producto) y valida stock" --> repoP
    srv -- "4: save(orden) y saveAll(líneas)" --> repoO
    repoO -- "5: INSERT orden_compra, orden_item" --> db
    srv -- "6: publishEvent(PedidoCreadoEvent)" --> pub
    pub -- "7: alCrearPedido(evento)" --> obs
    obs -- "8: registrarNuevaOrden(evento)" --> notif
    notif -- "9: save(NUEVA_ORDEN)" --> repoN
    repoN -- "10: INSERT notificacion" --> db
    agr -- "11: GET /notificaciones (JWT AGRICULTOR)" --> ctrl
```
