# ADR-002: Despliegue con Docker, Flyway y CD desde GitHub Actions

- **Estado:** Aceptada
- **Fecha:** Sprint 3
- **Decisores:** equipo AgroValle Connect

## Contexto
Hasta el Sprint 2 la base se creaba a mano con `schema.sql` y no había un servicio publicado. El tercer corte exige un
servicio en producción con chequeo de salud, esquema versionado y un pipeline de despliegue que no se ejecute si el CI falla.

## Decisión
1. **Contenedor Docker** multi-etapa (Maven + Java 17 → JRE 17 liviano, usuario sin privilegios). Funciona igual en Render
   y en Railway.
2. **Flyway** (`db/migration/V1__schema_inicial.sql`) crea el esquema; en producción `ddl-auto=validate`, así Hibernate solo
   verifica que las entidades coincidan. Una base local ya creada a mano se toma como versión 1 (`baseline-on-migrate`).
   Las pruebas siguen usando H2 con el esquema generado por Hibernate (`spring.flyway.enabled=false`).
3. **Configuración por perfil y variables de entorno:** `application-prod.yml` no contiene secretos; la base y `JWT_SECRET`
   llegan por variables de la plataforma.
4. **CD (`cd.yml`):** se dispara con `workflow_run` solo cuando el CI termina en verde sobre `main`, llama al Deploy Hook
   (secret `RENDER_DEPLOY_HOOK_URL`) y falla si `/api/v1/estado` no responde 200 en 10 minutos.
5. **`GET /api/v1/estado`** público como chequeo de salud para el pipeline y la plataforma.

## Alternativas descartadas
- *Hibernate `ddl-auto=update` en producción:* cambios de esquema sin control ni historial.
- *Despliegue automático de la plataforma al hacer push:* desplegaría aunque el CI fallara.
- *Kubernetes / VM propia:* excesivo para el alcance y el tiempo del proyecto.

## Consecuencias
- (+) Esquema reproducible y versionado; despliegue condicionado al CI; secretos fuera del repositorio.
- (−) Una migración ya aplicada no se edita: los cambios van en `V2__...`.
- (−) El plan gratuito del hosting «duerme» el servicio tras inactividad; se despierta con una consulta a `/api/v1/estado`.
