import { useState, type ReactNode } from "react";
import { useAuth } from "../core/auth/AuthContext";
import { LoadingScreen } from "../core/ui/LoadingScreen";
import { LoginPage } from "../features/auth/pages/LoginPage";
import { LandingPage } from "../features/landing/pages/LandingPage";

export function ProtectedRoute({ children }: { children: ReactNode }) {
  const { initialized, authenticated } = useAuth();
  const [mostrarLogin, setMostrarLogin] = useState(false);

  if (!initialized) {
    return <LoadingScreen label="Conectando con Keycloak…" />;
  }

  if (!authenticated) {
    return mostrarLogin ? <LoginPage /> : <LandingPage onIngresar={() => setMostrarLogin(true)} />;
  }

  return <>{children}</>;
}
