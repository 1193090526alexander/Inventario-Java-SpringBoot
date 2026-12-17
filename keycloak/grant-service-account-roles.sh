#!/usr/bin/env bash
# Keycloak no incluye los role-mappings del usuario de servicio en el realm
# export/import. Este script se corre UNA VEZ despues de levantar el
# contenedor desde cero (docker compose up -d keycloak) para darle a
# "inventario-api-admin" (el client que usa InventarioApi para hablar con la
# Admin API de Keycloak y crear usuarios de finca) los permisos manage-users
# y view-realm sobre el realm "inventario".
set -euo pipefail

KEYCLOAK_URL="http://localhost:8083"
REALM="inventario"

ADMIN_TOKEN=$(curl -s -X POST "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" \
  -d "grant_type=password" -d "client_id=admin-cli" -d "username=admin" -d "password=admin" \
  | sed -E 's/.*"access_token":"([^"]+)".*/\1/')

CLIENT_UUID=$(curl -s -H "Authorization: Bearer $ADMIN_TOKEN" \
  "$KEYCLOAK_URL/admin/realms/$REALM/clients?clientId=inventario-api-admin" \
  | node -e "let d='';process.stdin.on('data',c=>d+=c);process.stdin.on('end',()=>console.log(JSON.parse(d)[0].id))")

SA_USER_ID=$(curl -s -H "Authorization: Bearer $ADMIN_TOKEN" \
  "$KEYCLOAK_URL/admin/realms/$REALM/clients/$CLIENT_UUID/service-account-user" \
  | node -e "let d='';process.stdin.on('data',c=>d+=c);process.stdin.on('end',()=>console.log(JSON.parse(d).id))")

REALM_MGMT_CLIENT_ID=$(curl -s -H "Authorization: Bearer $ADMIN_TOKEN" \
  "$KEYCLOAK_URL/admin/realms/$REALM/clients?clientId=realm-management" \
  | node -e "let d='';process.stdin.on('data',c=>d+=c);process.stdin.on('end',()=>console.log(JSON.parse(d)[0].id))")

for ROLE_NAME in manage-users view-realm; do
  ROLE_JSON=$(curl -s -H "Authorization: Bearer $ADMIN_TOKEN" \
    "$KEYCLOAK_URL/admin/realms/$REALM/clients/$REALM_MGMT_CLIENT_ID/roles/$ROLE_NAME")
  curl -s -o /dev/null -w "asignar $ROLE_NAME: %{http_code}\n" \
    -X POST -H "Authorization: Bearer $ADMIN_TOKEN" -H "Content-Type: application/json" \
    "$KEYCLOAK_URL/admin/realms/$REALM/users/$SA_USER_ID/role-mappings/clients/$REALM_MGMT_CLIENT_ID" \
    -d "[$ROLE_JSON]"
done

echo "Listo. inventario-api-admin ya puede crear/editar usuarios en el realm $REALM."
