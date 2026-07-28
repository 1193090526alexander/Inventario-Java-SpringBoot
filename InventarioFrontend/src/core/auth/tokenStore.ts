/**
 * Guarda la sesión (tokens + claims) fuera de React, porque apiClient.ts
 * necesita leerla desde un módulo plano (no un componente). Sirve tanto a
 * la sesión iniciada por formulario propio (password grant) como a la
 * detectada silenciosamente por keycloak-js (check-sso) — ver AuthContext.
 * El refresh, una vez que hay tokens, siempre se hace con grant_type
 * refresh_token contra Keycloak directamente (funciona igual sin importar
 * cómo se obtuvieron los tokens originales).
 */

export interface RespuestaToken {
  access_token: string;
  refresh_token: string;
  id_token?: string;
  expires_in: number;
}

export interface Sesion {
  accessToken: string;
  refreshToken: string;
  idToken?: string;
  tokenParsed: Record<string, unknown>;
  expiresAt: number;
}

type Refrescador = () => Promise<RespuestaToken>;

let sesion: Sesion | null = null;
let refrescador: Refrescador | null = null;
let refrescando: Promise<string | undefined> | null = null;
const listeners = new Set<() => void>();

function decodificarJwt(token: string): Record<string, unknown> {
  const payload = token.split(".")[1] ?? "";
  const normalizado = payload.replace(/-/g, "+").replace(/_/g, "/");
  const json = decodeURIComponent(
    atob(normalizado)
      .split("")
      .map((c) => "%" + c.charCodeAt(0).toString(16).padStart(2, "0"))
      .join(""),
  );
  return JSON.parse(json) as Record<string, unknown>;
}

/** Registra la función que sabe cómo pedir un refresh_token nuevo — se
 * inyecta desde keycloakDirectGrant.ts para evitar un ciclo de imports. */
export function registrarRefrescador(fn: Refrescador) {
  refrescador = fn;
}

export function establecerSesion(respuesta: RespuestaToken) {
  sesion = {
    accessToken: respuesta.access_token,
    refreshToken: respuesta.refresh_token,
    idToken: respuesta.id_token,
    tokenParsed: decodificarJwt(respuesta.access_token),
    expiresAt: Date.now() + respuesta.expires_in * 1000,
  };
  listeners.forEach((l) => l());
}

export function limpiarSesion() {
  sesion = null;
  listeners.forEach((l) => l());
}

export function sesionActual(): Sesion | null {
  return sesion;
}

export function suscribirse(listener: () => void): () => void {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

/** Token listo para usar en un header Authorization; refresca solo si está
 * por vencer (margen de 30s) o ya vencido. Si el refresh falla, limpia la
 * sesión (el resto de la app reacciona vía suscribirse/AuthContext). */
export async function obtenerTokenValido(): Promise<string | undefined> {
  if (!sesion) return undefined;
  if (sesion.expiresAt - Date.now() > 30_000) {
    return sesion.accessToken;
  }
  if (!refrescando) {
    refrescando = refrescarToken().finally(() => {
      refrescando = null;
    });
  }
  return refrescando;
}

async function refrescarToken(): Promise<string | undefined> {
  if (!sesion || !refrescador) {
    limpiarSesion();
    return undefined;
  }
  try {
    const data = await refrescador();
    establecerSesion(data);
    return data.access_token;
  } catch {
    limpiarSesion();
    return undefined;
  }
}
