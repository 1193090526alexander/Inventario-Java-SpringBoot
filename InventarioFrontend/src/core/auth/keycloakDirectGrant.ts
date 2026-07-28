import { KEYCLOAK_CLIENT_ID, KEYCLOAK_REALM, KEYCLOAK_URL } from "./keycloak";
import { establecerSesion, limpiarSesion, registrarRefrescador, sesionActual, type RespuestaToken } from "./tokenStore";

/**
 * Login propio (Direct Access Grant / "password grant") en vez del redirect
 * de keycloak-js: el formulario de InventarioFrontend le manda el
 * usuario/contraseña directo a Keycloak, sin pasar por la pantalla propia
 * de Keycloak. Requiere que el cliente "inventario-api" tenga habilitado
 * "Direct access grants" en Keycloak (Clients -> inventario-api -> Settings).
 */
const TOKEN_ENDPOINT = `${KEYCLOAK_URL}/realms/${KEYCLOAK_REALM}/protocol/openid-connect/token`;
const LOGOUT_ENDPOINT = `${KEYCLOAK_URL}/realms/${KEYCLOAK_REALM}/protocol/openid-connect/logout`;

async function pedirToken(campos: Record<string, string>): Promise<RespuestaToken> {
  const response = await fetch(TOKEN_ENDPOINT, {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({ client_id: KEYCLOAK_CLIENT_ID, ...campos }).toString(),
  });
  if (!response.ok) {
    throw new Error("Usuario o contraseña incorrectos");
  }
  return (await response.json()) as RespuestaToken;
}

export async function iniciarSesionConCredenciales(usuario: string, contrasena: string): Promise<void> {
  const data = await pedirToken({ grant_type: "password", username: usuario, password: contrasena });
  establecerSesion(data);
}

export async function cerrarSesionKeycloak(): Promise<void> {
  const sesion = sesionActual();
  limpiarSesion();
  if (!sesion) return;
  try {
    await fetch(LOGOUT_ENDPOINT, {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: new URLSearchParams({ client_id: KEYCLOAK_CLIENT_ID, refresh_token: sesion.refreshToken }).toString(),
    });
  } catch {
    // best-effort: si Keycloak no responde, la sesión local ya se limpió igual.
  }
}

registrarRefrescador(() => {
  const sesion = sesionActual();
  if (!sesion) {
    return Promise.reject(new Error("No hay sesión activa para refrescar"));
  }
  return pedirToken({ grant_type: "refresh_token", refresh_token: sesion.refreshToken });
});
