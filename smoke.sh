#!/usr/bin/env bash
# Prueba de humo del flujo de la demo contra producción.  Uso: ./smoke.sh https://TU-SERVICIO.onrender.com
# Requiere curl y python. Usa correos únicos por ejecución, así que se puede repetir.
set -euo pipefail
URL="${1:?Uso: $0 URL_BASE}"; URL="${URL%/}"
S=$(date +%s); AGR="agr$S@correo.com"; COM="com$S@correo.com"; PASS="clave12345"
J='Content-Type: application/json'
campo() { python -c "import sys,json;print(json.load(sys.stdin)['$1'])"; }
paso() { echo; echo "== $1"; }

paso "1. Estado";            curl -fsS "$URL/api/v1/estado"
paso "2. Registro agricultor"
curl -fsS -X POST "$URL/api/v1/auth/register" -H "$J" -d "{\"nombre\":\"Pedro Perez\",\"ubicacion_valle\":\"Dagua\",\"cedula\":\"$S\",\"correo\":\"$AGR\",\"contrasena\":\"$PASS\"}"
paso "3. Registro comprador"
curl -fsS -X POST "$URL/api/v1/auth/register-comprador" -H "$J" -d "{\"nombre\":\"Luis Gomez\",\"ubicacion_valle\":\"Cali\",\"direccion_entrega\":\"Calle 5 # 10-20\",\"correo\":\"$COM\",\"contrasena\":\"$PASS\"}"
paso "4. Login (JWT)"
TA=$(curl -fsS -X POST "$URL/api/v1/auth/login" -H "$J" -d "{\"correo\":\"$AGR\",\"contrasena\":\"$PASS\"}" | campo token)
TC=$(curl -fsS -X POST "$URL/api/v1/auth/login" -H "$J" -d "{\"correo\":\"$COM\",\"contrasena\":\"$PASS\"}" | campo token)
echo "tokens obtenidos"
paso "5. Publicar cosecha"
FECHA=$(python -c "import datetime;print(datetime.date.today()+datetime.timedelta(days=7))")
PID=$(curl -fsS -X POST "$URL/api/v1/productos" -H "Authorization: Bearer $TA" -H "$J" \
  -d "{\"tipo\":\"Mango\",\"cantidad\":100,\"unidad_medida\":\"KG\",\"precio_unitario\":3500,\"fecha_cosecha\":\"$FECHA\"}" | campo id)
echo "producto id=$PID"
paso "6. Filtro por municipio";  curl -fsS "$URL/api/v1/productos?municipio=Dagua"
paso "7. Pedido del comprador"
curl -fsS -X POST "$URL/api/v1/pedidos" -H "Authorization: Bearer $TC" -H "$J" -d "{\"items\":[{\"producto_id\":$PID,\"cantidad\":10}]}"
paso "8. Notificación al agricultor (Observer)"
curl -fsS "$URL/api/v1/notificaciones" -H "Authorization: Bearer $TA"
paso "9. Promedio de precios";   curl -fsS "$URL/api/v1/precios/promedio?producto=Mango"
echo; echo "FLUJO COMPLETO OK"
