import Keycloak from "keycloak-js";

/**
 * Apunta al realm "inventario" levantado con docker-compose.yml en la raíz
 * del proyecto backend (puerto 8083) y al client público "inventario-api"
 * (sin client secret porque es una SPA). Se exportan como constantes porque
 * keycloakDirectGrant.ts las necesita para hablar directo con el endpoint de
 * token, sin pasar por el flujo de redirect de keycloak-js.
 */
export const KEYCLOAK_URL = "http://localhost:8083";
export const KEYCLOAK_REALM = "inventario";
export const KEYCLOAK_CLIENT_ID = "inventario-api";

/**
 * Instancia única de Keycloak para toda la app. Solo se usa para: detectar
 * silenciosamente una sesión SSO ya activa al cargar (onLoad: "check-sso") y
 * para "Crear cuenta" (el registro solo existe como página propia de
 * Keycloak). El login normal ya no pasa por keycloak.login() — ver
 * keycloakDirectGrant.ts y tokenStore.ts.
 */
const keycloak = new Keycloak({
  url: KEYCLOAK_URL,
  realm: KEYCLOAK_REALM,
  clientId: KEYCLOAK_CLIENT_ID,
});

export default keycloak;
