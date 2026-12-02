# Guía de despliegue en producción

Servicio web (Docker) y base PostgreSQL en Render, con despliegue continuo desde GitHub Actions. Railway sirve igual: usa
el mismo `Dockerfile` y las mismas variables. Las migraciones las ejecuta Flyway al arrancar sobre la base vacía.

## 1. Base de datos
1. En Render: **New → PostgreSQL**. Elige la región más cercana y el plan gratuito (basta para la sustentación).
2. Anota **Hostname, Port, Database, Username y Password** (sección *Connections*). Para el servicio usa el *Internal*
   hostname si el servicio está en la misma región.

## 2. Servicio web
1. **New → Web Service**, conecta el repositorio de GitHub, *Runtime: Docker* (usa el `Dockerfile` de la raíz).
2. En **Auto-Deploy** elige *Off* (el despliegue lo dispara `cd.yml` solo cuando el CI queda en verde).
3. **Health Check Path:** `/api/v1/estado`.
4. **Environment Variables:**

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_HOST` | hostname de la base |
| `DB_PORT` | `5432` |
| `DB_NAME` | nombre de la base |
| `DB_USER` | usuario |
| `DB_PASSWORD` | contraseña |
| `DB_SSLMODE` | `require` si usas el hostname externo; `prefer` con el interno |
| `JWT_SECRET` | genera uno con `openssl rand -base64 48` (mínimo 32 caracteres) |
| `JWT_EXPIRATION_MS` | `3600000` |
| `APP_VERSION` | `3.0.0` |

5. Crea el servicio. En el primer arranque Flyway crea las 14 tablas y los datos de catálogo (roles, municipios, categorías).
6. Copia la **URL pública** (`https://<nombre>.onrender.com`). Comprueba `https://<nombre>.onrender.com/api/v1/estado`.

## 3. Despliegue continuo
1. En Render: servicio → **Settings → Deploy Hook**; copia la URL.
2. En GitHub: **Settings → Secrets and variables → Actions → New repository secret**:
   - `RENDER_DEPLOY_HOOK_URL`: la URL del Deploy Hook.
   - `PROD_URL`: la URL pública del servicio, sin barra final.
3. `cd.yml` se ejecuta cuando el workflow «Integración Continua AgroValle Connect» termina en verde sobre `main`, dispara el
   Deploy Hook y espera hasta 10 minutos a que `/api/v1/estado` responda `200`. También puede lanzarse a mano desde la
   pestaña *Actions → Despliegue Continuo → Run workflow*.

## 4. Prueba de humo de la demo (reemplaza `URL`)
```bash
curl URL/api/v1/estado
curl -X POST URL/api/v1/auth/register -H 'Content-Type: application/json' -d '{"nombre":"Pedro Perez","ubicacion_valle":"Dagua","cedula":"1130456789","correo":"pedro@correo.com","contrasena":"clave12345"}'
curl -X POST URL/api/v1/auth/register-comprador -H 'Content-Type: application/json' -d '{"nombre":"Luis Gomez","ubicacion_valle":"Cali","direccion_entrega":"Calle 5 # 10-20","correo":"luis@correo.com","contrasena":"clave12345"}'
# Login de cada uno -> copiar "token"
curl -X POST URL/api/v1/auth/login -H 'Content-Type: application/json' -d '{"correo":"pedro@correo.com","contrasena":"clave12345"}'
# Agricultor publica (ver cuerpo exacto en docs/sprints/sprint-2-review.md)
curl -X POST URL/api/v1/productos -H "Authorization: Bearer TOKEN_AGRICULTOR" -H 'Content-Type: application/json' -d '{...}'
# Comprador ordena el producto publicado (id devuelto al publicar)
curl -X POST URL/api/v1/pedidos -H "Authorization: Bearer TOKEN_COMPRADOR" -H 'Content-Type: application/json' -d '{"items":[{"producto_id":1,"cantidad":10}]}'
# Agricultor ve la notificación; cualquiera consulta el promedio
curl URL/api/v1/notificaciones -H "Authorization: Bearer TOKEN_AGRICULTOR"
curl "URL/api/v1/precios/promedio?producto=Mango"
```

## 5. Problemas frecuentes
- *Arranca y se cae con «Connection refused / password authentication failed»*: revisa `DB_HOST`, `DB_USER`, `DB_PASSWORD`.
- *«SSL required»*: usa `DB_SSLMODE=require`.
- *«Schema-validation: missing table»*: la base ya tenía tablas creadas a mano; bórrala y crea una vacía (Flyway la llena).
- *El plan gratuito «duerme» el servicio*: abre `/api/v1/estado` un minuto antes de la demo para despertarlo.
