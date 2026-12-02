# ADR-001: Arquitectura MVC en cuatro capas con Strategy y Observer

- **Estado:** Aceptada
- **Fecha:** Sprint 3 (documenta decisiones tomadas desde el Sprint 1)
- **Decisores:** equipo AgroValle Connect

## Contexto
El sistema conecta agricultores del Valle del Cauca con compradores. Debe poder crecer historia por historia (15 HU),
mantener las reglas de negocio probadas sin levantar la base de datos y permitir que módulos nuevos reaccionen a hechos
del dominio (publicar un producto, crear una orden) sin modificar el código que los origina.

## Decisión
1. **Cuatro capas:** presentación (`controller` + `dto`), negocio (`service`), persistencia (`repository` + `model`) y
   seguridad transversal (`security`). Los controladores solo validan y delegan; las reglas viven en los servicios.
2. **Inyección de dependencias por constructor** y servicios sin estado, para poder probarlos con Mockito.
3. **Strategy** para el cálculo de la comisión por zona del Valle (`SelectorComision` elige entre tres estrategias según
   el municipio). Agregar una zona nueva es agregar una clase, sin tocar el servicio (OCP).
4. **Observer** con los eventos de Spring (`ApplicationEventPublisher` y `@EventListener`):
   `ProductoPublicadoEvent` registra la trazabilidad y `PedidoCreadoEvent` genera la notificación del agricultor (HU-12).
   El listener se ejecuta en la misma transacción que la orden: se guardan ambas o ninguna.
5. **Specification** de Spring Data para componer los filtros de búsqueda de productos (HU-04).
6. **Reloj inyectable (`Clock`)** para que las reglas que dependen de la hora (fecha de cosecha, ventana de 24 h del
   precio promedio) sean deterministas en las pruebas.

## Alternativas descartadas
- *Servicio monolítico que notifica directamente:* acopla `PedidoService` a las notificaciones y obliga a modificarlo en
  cada nuevo aviso.
- *Cola de mensajes externa (RabbitMQ/Kafka):* la escala del proyecto no la justifica y añade infraestructura que
  desplegar.
- *Eventos asíncronos o `@TransactionalEventListener(AFTER_COMMIT)`:* se prefirió el listener síncrono para garantizar
  consistencia entre orden y notificación.

## Consecuencias
- (+) Reglas de negocio con cobertura de pruebas del 95 %; módulos desacoplados.
- (+) Nuevos observadores (HU-09, HU-10, HU-05) se agregan sin tocar `PedidoService`.
- (−) Un fallo en el listener revierte la orden completa (decisión deliberada).
- (−) El Strategy implementado calcula **comisión por municipio**, no el flete; ver nota en la documentación de
  arquitectura sobre el nombre del patrón.
