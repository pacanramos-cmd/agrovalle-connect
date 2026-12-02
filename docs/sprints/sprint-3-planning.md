# Sprint 3 — Planning (borrador para validar con el equipo)

**Sprint Goal:** Dejar el servicio en producción con despliegue continuo y completar el flujo de la demo (registro, login,
publicar, filtrar, promedio de precios y orden con notificación al agricultor).

> Este documento lo redactó el asistente a partir del trabajo técnico realizado. El equipo debe revisar los puntos, las
> fechas y los responsables antes de entregarlo. Lo marcado con **[COMPLETAR]** solo lo puede confirmar el equipo.

| Campo | Valor |
|---|---|
| Duración | Desde el cierre del Sprint 2 (4 de noviembre de 2026) hasta la sustentación **[COMPLETAR fechas exactas]** |
| Capacidad/velocidad de referencia | Sprint 2: 8 de 8 puntos comprometidos |

## Historias seleccionadas
| HU | Historia | Prioridad | Puntos | Alcance entregado |
|---|---|---|---|---|
| HU-03 | Precio promedio regional | Must | **[COMPLETAR según BACKLOG]** | `GET /api/v1/precios/promedio`: media de las transacciones de las últimas 24 h, sin canceladas |
| HU-08 | Creación de orden de compra | Must | **[COMPLETAR según BACKLOG]** | `POST /api/v1/pedidos`: valida stock y un solo agricultor; no descuenta inventario |
| HU-12 | Notificación al agricultor | Should | **[COMPLETAR según BACKLOG]** | `GET /api/v1/notificaciones` + Observer sobre `PedidoCreadoEvent` |

Trabajo habilitador sin puntos: registro de comprador (`POST /api/v1/auth/register-comprador`), Flyway, `GET /api/v1/estado`,
Dockerfile, `application-prod.yml`, `cd.yml`, documentación (UML en Mermaid, ADR, métricas).

## Fuera de alcance de este sprint
HU-05, HU-06, HU-07, HU-09, HU-10, HU-11, HU-14 y HU-15 quedan en el backlog; su diseño está en `docs/diseno/diagramas-uml.md`.
El descuento de inventario al crear una orden queda como mejora futura.

## Riesgos
- Migración de Spring Boot 4.1.1 a 3.5.16 para cumplir la especificación (ver ADR-003): se valida con `mvn verify` y el CI.
- Plan gratuito del hosting: el servicio puede tardar en despertar.

## Tablero
Las tareas del sprint se registran en el tablero Kanban (Backlog, Ready, In progress, In review, Done) con límites WIP
In progress ≤ 3 e In review ≤ 2. **[COMPLETAR: enlace a la iteración Sprint 3]**
