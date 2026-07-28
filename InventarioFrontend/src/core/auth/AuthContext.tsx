import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import keycloak from "./keycloak";
import { cerrarSesionKeycloak, iniciarSesionConCredenciales } from "./keycloakDirectGrant";
import { establecerSesion, sesionActual, suscribirse } from "./tokenStore";
import { resetBrandColor } from "../branding";

export interface AuthContextValue {
  initialized: boolean;
  authenticated: boolean;
  username: string | null;
  roles: string[];
  hasRole: (role: string) => boolean;
  isAdmin: boolean;
  /** Personal de HEXORA: registra empresas y administra sus módulos habilitados. */
  isSuperAdmin: boolean;
  /** idcliente incrustado en el token (solo presente para usuarios con rol CLIENTE). */
  idclienteFinca: string | null;
  /** idempresa incrustado en el token — solo presente para cuentas de una empresa registrada. */
  idempresa: string | null;
  /** Login propio (formulario de LoginPage) — password grant directo contra Keycloak. */
  loginConCredenciales: (usuario: string, contrasena: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [initialized, setInitialized] = useState(false);
  const [tick, setTick] = useState(0);

  useEffect(() => {
    const dejarDeEscuchar = suscribirse(() => setTick((t) => t + 1));

    keycloak
      .init({
        onLoad: "check-sso",
        silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html`,
        pkceMethod: "S256",
      })
      .then((auth) => {
        // Sesión SSO ya activa en el navegador (ej. justo después de "Crear
        // cuenta"): se traspasa a tokenStore para que, de ahí en adelante,
        // todo (incluido el refresh) pase por el mismo camino que el login
        // propio, sin depender más de la instancia de keycloak-js.
        if (auth && keycloak.token && keycloak.refreshToken && keycloak.tokenParsed?.exp) {
          establecerSesion({
            access_token: keycloak.token,
            refresh_token: keycloak.refreshToken,
            id_token: keycloak.idToken,
            expires_in: Math.max(1, keycloak.tokenParsed.exp - Math.floor(Date.now() / 1000)),
          });
        }
        setInitialized(true);
      })
      .catch(() => setInitialized(true));

    return dejarDeEscuchar;
  }, []);

  const sesion = sesionActual();
  const tokenParsed = sesion?.tokenParsed;
  const roles = (tokenParsed?.realm_access as { roles?: string[] } | undefined)?.roles ?? [];

  const value = useMemo<AuthContextValue>(
    () => ({
      initialized,
      authenticated: sesion !== null,
      username:
        (tokenParsed?.preferred_username as string | undefined) ??
        (tokenParsed?.given_name as string | undefined) ??
        null,
      roles,
      hasRole: (role: string) => roles.includes(role),
      isAdmin: roles.includes("ADMIN"),
      isSuperAdmin: roles.includes("SUPERADMIN"),
      idclienteFinca: (tokenParsed?.idcliente as string | undefined) ?? null,
      idempresa: (tokenParsed?.idempresa as string | undefined) ?? null,
      loginConCredenciales: (usuario: string, contrasena: string) => iniciarSesionConCredenciales(usuario, contrasena),
      logout: () => {
        resetBrandColor();
        cerrarSesionKeycloak();
        keycloak.clearToken();
      },
    }),
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [initialized, tick],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("useAuth debe usarse dentro de <AuthProvider>");
  }
  return ctx;
}
