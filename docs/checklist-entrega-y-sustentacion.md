# Checklist de entrega y guion de sustentación — Corte III

Sustentación: jueves 3 de diciembre de 2026, 15 minutos por célula (presentación ejecutiva, demo en vivo en producción,
inspección de CI/CD e inquisición técnica). Se sube **un único archivo** (el informe PDF) con los enlaces públicos.

## 1. Checklist frente a los requisitos de la entrega
| Requisito | Evidencia en el repositorio | Estado |
|---|---|---|
| Java 17 y Spring Boot 3.x | `pom.xml` (parent 3.5.16, `java.version` 17), ADR-003 | Hecho; verificar con `mvn verify` |
| Arquitectura MVC en 4 capas | `docs/diseno/arquitectura-mvc-gof.md`, paquetes `controller/service/repository/model` | Hecho |
| Autenticación JWT | `security/`, HU-13, pruebas de 401/403 | Hecho |
| PostgreSQL en 3FN con Flyway | `src/main/resources/db/migration/V1__schema_inicial.sql`, `docs/diseno/modelo-datos.md` | Hecho |
| Principios SOLID | `docs/diseno/arquitectura-mvc-gof.md` §6 y la tabla de la sección 3 de este documento | Hecho |
| Patrones GoF (Strategy u Observer) | Strategy: `SelectorComision`; Observer: `ProductoPublicadoEvent`, `PedidoCreadoEvent` | Hecho (ambos) |
| Checkstyle con 0 errores | `mvn checkstyle:check` y job `build-and-test` | **Verificar** |
| JaCoCo ≥ 60 % | `mvn verify`; 95 % al cierre del Sprint 2 | **Verificar** |
| Workflows `ci.yml` y `cd.yml` activos | `.github/workflows/` | CI existe; CD **requiere los 2 secrets** |
| Producción responde 200 OK | `GET <URL>/api/v1/estado` | **Pendiente: desplegar** (`docs/despliegue.md`) |
| Tag `v3.0.0-final` | `git tag v3.0.0-final && git push origin v3.0.0-final` | **Pendiente** |
| Carpetas oficiales | `docs/diseno`, `docs/architecture-decisions`, `docs/metrics`, `docs/requirements`, `docs/sprints` | Hecho |
| UML en Mermaid.js | `docs/diseno/diagramas-uml.md` (7 diagramas) | Hecho |
| Métricas: Velocity, CFD, Lead/Cycle | `docs/metrics/` y `scripts/metricas_github.py` | **Ejecutar el script y completar** |
| Protección de `main` | GitHub → Settings → Branches (la activa el dueño del repo) | **Pendiente** |

## 2. Orden recomendado para hoy
1. Aplicar el parche en una rama (`git checkout -b feature/sprint-3-entrega-final`, `git apply sprint3-agrovalle.patch`),
   correr `mvn clean verify`, subir la rama y abrir el Pull Request; esperar el CI en verde.
2. Fusionar a `main` con aprobación de un compañero (idealmente después de activar la protección).
3. Desplegar según `docs/despliegue.md` y comprobar `/api/v1/estado`.
4. Ejecutar `scripts/metricas_github.py`, completar `velocity.csv`, las tablas y los **[COMPLETAR]** de `docs/sprints` y `docs/metrics`.
5. Crear y subir el tag `v3.0.0-final`.
6. Completar el número de equipo y la URL de producción en el informe PDF y subirlo.

## 3. Evidencia SOLID en el código (para la inquisición técnica)
| Principio | Dónde se ve |
|---|---|
| S — Responsabilidad única | `PedidoController` solo valida y delega; `PedidoService` aplica reglas; `PedidoMapper` convierte; `NotificacionService` guarda avisos |
| O — Abierto/Cerrado | Una zona nueva de comisión es una clase `Strategy` nueva; un nuevo aviso es un nuevo `@EventListener`, sin tocar `PedidoService` |
| L — Sustitución de Liskov | Las estrategias de comisión son intercambiables detrás de la misma interfaz y se prueban con el mismo contrato |
| I — Segregación de interfaces | Repositorios pequeños por agregado (`CompradorRepository`, `NotificacionRepository`…) en lugar de uno gigante |
| D — Inversión de dependencias | Servicios dependen de interfaces (`ApplicationEventPublisher`, `PasswordEncoder`, repositorios, `Clock`) inyectadas por constructor |

## 4. Guion de 15 minutos
| Min | Quién | Contenido |
|---|---|---|
| 0–2 | Presentador 1 | Problema (agricultores del Valle sin acceso directo al comprador), objetivo y alcance entregado (HU-01, 13, 02, 04, 03, 08, 12) |
| 2–4 | Presentador 2 | Arquitectura en 4 capas, patrones Strategy y Observer y SOLID (usar `diagramas-uml.md`, colaboración nº 7) |
| 4–10 | Presentador 3 | **Demo en vivo en producción:** `/api/v1/estado` → registro agricultor y comprador → login → publicar producto → filtrar → comprador crea orden → agricultor ve la notificación → precio promedio (guion curl/Postman en `docs/despliegue.md` §4). Tener los tokens listos en variables de Postman. |
| 10–12 | Presentador 4 | Inspección de CI/CD: pestaña Actions (CI verde, CD verde), tag `v3.0.0-final`, Checkstyle y JaCoCo, secrets sin credenciales en el repo |
| 12–15 | Todos | Preguntas |

Consejo: despertar el servicio gratuito 2 minutos antes y tener una orden de respaldo ya creada por si falla la red.

## 5. Preguntas probables y respuestas cortas
- **¿Por qué Flyway y `ddl-auto=validate`?** El esquema queda versionado y reproducible; Hibernate solo verifica que las entidades coincidan (ADR-002).
- **¿Por qué la notificación va en un listener y no dentro de `PedidoService`?** Desacopla el módulo de pedidos del de notificaciones (OCP); los dos se guardan en la misma transacción (ADR-001).
- **¿Qué pasa si falla la notificación?** La orden se revierte: es una decisión deliberada de consistencia.
- **¿Cómo se calcula el promedio de HU-03?** Media aritmética de los precios unitarios de las últimas 24 h, sin órdenes canceladas, en `BigDecimal` redondeado a 2 decimales.
- **¿El inventario se descuenta al ordenar?** No en este corte: se valida la disponibilidad; el descuento queda como mejora (se explica como límite conocido).
- **¿Por qué el Strategy es de comisión y no de fletes?** La comisión por zona del Valle es la variación del negocio implementada; la estructura (interfaz + selector + estrategias por zona) es la misma que usaría un cálculo de flete.
- **¿Cómo evitan desplegar código roto?** `cd.yml` solo corre cuando `ci.yml` termina en verde sobre `main` y falla si `/api/v1/estado` no responde 200.
- **¿Dónde están los secretos?** En variables de entorno de la plataforma y en GitHub Secrets; ninguna credencial está en el repositorio.
- **¿Por qué Spring Boot 3.5.16?** Lo exige la especificación; se migró desde 4.1.1 (ADR-003).
