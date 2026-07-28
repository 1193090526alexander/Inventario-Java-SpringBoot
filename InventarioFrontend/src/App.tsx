import type { ReactNode } from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, useAuth } from "./core/auth/AuthContext";
import { ToastProvider } from "./core/ui/ToastProvider";
import { AppLayout } from "./app/AppLayout";
import { InicioPage } from "./app/InicioPage";
import { ProtectedRoute } from "./app/ProtectedRoute";
import { ClientesPage } from "./features/clientes/pages/ClientesPage";
import { EspeciesPage } from "./features/especies/pages/EspeciesPage";
import { CepasPage } from "./features/cepas/pages/CepasPage";
import { SedesPage } from "./features/sedes/pages/SedesPage";
import { CepaClientePage } from "./features/cepacliente/pages/CepaClientePage";
import { NuevoPedidoPage } from "./features/pedidos/pages/NuevoPedidoPage";
import { PedidosPage } from "./features/pedidos/pages/PedidosPage";
import { UsuariosFincaPage } from "./features/usuariosfinca/pages/UsuariosFincaPage";
import { DemandaPage } from "./features/demanda/pages/DemandaPage";
import { ProduccionPage } from "./features/demanda/pages/ProduccionPage";
import { ConfiguracionPage } from "./features/demanda/pages/ConfiguracionPage";
import { CalidadEsperandoPage } from "./features/demanda/pages/CalidadEsperandoPage";
import { CalidadEvaluarPage } from "./features/demanda/pages/CalidadEvaluarPage";
import { CalidadHistorialPage } from "./features/demanda/pages/CalidadHistorialPage";
import { KardexPage } from "./features/demanda/pages/KardexPage";
import { EmpresasPage } from "./features/empresas/pages/EmpresasPage";
import { EmpleadosPage } from "./features/empleados/pages/EmpleadosPage";
import { DespachosPage } from "./features/despachos/pages/DespachosPage";
import { TransportadorasPage } from "./features/transportadoras/pages/TransportadorasPage";

/**
 * Cada rol acotado (CLIENTE, PRODUCCION, CALIDAD) tiene una única sección a
 * la que puede volver cuando intenta entrar a una ruta que no le
 * corresponde; SUPERADMIN vuelve siempre a /empresas. null = no es un rol
 * acotado (ADMIN/USUARIO/cuentas de antes de esta funcionalidad), no hay que
 * redirigir.
 */
function rutaDeVuelta(hasRole: (rol: string) => boolean, isSuperAdmin: boolean): string | null {
  if (isSuperAdmin) return "/empresas";
  if (hasRole("CLIENTE")) return "/pedidos";
  if (hasRole("PRODUCCION")) return "/demanda";
  if (hasRole("CALIDAD")) return "/calidad-esperando";
  return null;
}

/** Páginas de administración (catálogo, clientes, empleados, configuración…):
 * solo ADMIN/USUARIO — ningún rol acotado (CLIENTE/PRODUCCION/CALIDAD) entra. */
function SoloAdministracion({ children }: { children: ReactNode }) {
  const { hasRole, isSuperAdmin } = useAuth();
  const vuelta = rutaDeVuelta(hasRole, isSuperAdmin);
  if (vuelta) {
    return <Navigate to={vuelta} replace />;
  }
  return <>{children}</>;
}

/** /pedidos y /pedidos/nuevo: ADMIN/USUARIO/CLIENTE — PRODUCCION y CALIDAD
 * quedan encerrados en sus propios módulos, igual que CLIENTE en Pedidos. */
function SoloPedidos({ children }: { children: ReactNode }) {
  const { hasRole, isSuperAdmin } = useAuth();
  if (isSuperAdmin) {
    return <Navigate to="/empresas" replace />;
  }
  if (hasRole("PRODUCCION")) {
    return <Navigate to="/demanda" replace />;
  }
  if (hasRole("CALIDAD")) {
    return <Navigate to="/calidad-esperando" replace />;
  }
  return <>{children}</>;
}

/** /demanda y /produccion: ADMIN/USUARIO/PRODUCCION. */
function SoloDemandaProduccion({ children }: { children: ReactNode }) {
  const { hasRole, isSuperAdmin } = useAuth();
  if (isSuperAdmin) {
    return <Navigate to="/empresas" replace />;
  }
  if (hasRole("CLIENTE")) {
    return <Navigate to="/pedidos" replace />;
  }
  if (hasRole("CALIDAD")) {
    return <Navigate to="/calidad-esperando" replace />;
  }
  return <>{children}</>;
}

/** Las 3 páginas de Calidad + Kardex: ADMIN/USUARIO/CALIDAD. */
function SoloCalidad({ children }: { children: ReactNode }) {
  const { hasRole, isSuperAdmin } = useAuth();
  if (isSuperAdmin) {
    return <Navigate to="/empresas" replace />;
  }
  if (hasRole("CLIENTE")) {
    return <Navigate to="/pedidos" replace />;
  }
  if (hasRole("PRODUCCION")) {
    return <Navigate to="/demanda" replace />;
  }
  return <>{children}</>;
}

/** Fuera de /empresas, un SUPERADMIN siempre vuelve a /empresas. Usado solo
 * para "/" (Inicio): cualquier otro rol, incluidos los acotados, puede ver
 * su propio resumen de acceso ahí. */
function NoSuperAdmin({ children }: { children: ReactNode }) {
  const { isSuperAdmin } = useAuth();
  if (isSuperAdmin) {
    return <Navigate to="/empresas" replace />;
  }
  return <>{children}</>;
}

/** Solo el personal de HEXORA (rol SUPERADMIN) entra a /empresas. */
function SoloSuperAdmin({ children }: { children: ReactNode }) {
  const { isSuperAdmin } = useAuth();
  if (!isSuperAdmin) {
    return <Navigate to="/" replace />;
  }
  return <>{children}</>;
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ToastProvider>
          <ProtectedRoute>
            <Routes>
              <Route element={<AppLayout />}>
                <Route
                  index
                  element={
                    <NoSuperAdmin>
                      <InicioPage />
                    </NoSuperAdmin>
                  }
                />
                <Route
                  path="/empresas"
                  element={
                    <SoloSuperAdmin>
                      <EmpresasPage />
                    </SoloSuperAdmin>
                  }
                />
                <Route
                  path="/especies"
                  element={
                    <SoloAdministracion>
                      <EspeciesPage />
                    </SoloAdministracion>
                  }
                />
                <Route
                  path="/clientes"
                  element={
                    <SoloAdministracion>
                      <ClientesPage />
                    </SoloAdministracion>
                  }
                />
                <Route
                  path="/cepas"
                  element={
                    <SoloAdministracion>
                      <CepasPage />
                    </SoloAdministracion>
                  }
                />
                <Route
                  path="/sedes"
                  element={
                    <SoloAdministracion>
                      <SedesPage />
                    </SoloAdministracion>
                  }
                />
                <Route
                  path="/cepas-cliente"
                  element={
                    <SoloAdministracion>
                      <CepaClientePage />
                    </SoloAdministracion>
                  }
                />
                <Route
                  path="/usuarios-finca"
                  element={
                    <SoloAdministracion>
                      <UsuariosFincaPage />
                    </SoloAdministracion>
                  }
                />
                <Route
                  path="/empleados"
                  element={
                    <SoloAdministracion>
                      <EmpleadosPage />
                    </SoloAdministracion>
                  }
                />
                <Route
                  path="/pedidos/nuevo"
                  element={
                    <SoloPedidos>
                      <NuevoPedidoPage />
                    </SoloPedidos>
                  }
                />
                <Route
                  path="/pedidos"
                  element={
                    <SoloPedidos>
                      <PedidosPage />
                    </SoloPedidos>
                  }
                />
                <Route
                  path="/demanda"
                  element={
                    <SoloDemandaProduccion>
                      <DemandaPage />
                    </SoloDemandaProduccion>
                  }
                />
                <Route
                  path="/produccion"
                  element={
                    <SoloDemandaProduccion>
                      <ProduccionPage />
                    </SoloDemandaProduccion>
                  }
                />
                <Route
                  path="/configuracion"
                  element={
                    <SoloAdministracion>
                      <ConfiguracionPage />
                    </SoloAdministracion>
                  }
                />
                <Route
                  path="/calidad-esperando"
                  element={
                    <SoloCalidad>
                      <CalidadEsperandoPage />
                    </SoloCalidad>
                  }
                />
                <Route
                  path="/calidad-evaluar"
                  element={
                    <SoloCalidad>
                      <CalidadEvaluarPage />
                    </SoloCalidad>
                  }
                />
                <Route
                  path="/calidad-historial"
                  element={
                    <SoloCalidad>
                      <CalidadHistorialPage />
                    </SoloCalidad>
                  }
                />
                <Route
                  path="/kardex"
                  element={
                    <SoloCalidad>
                      <KardexPage />
                    </SoloCalidad>
                  }
                />
                <Route
                  path="/despachos"
                  element={
                    <SoloAdministracion>
                      <DespachosPage />
                    </SoloAdministracion>
                  }
                />
                <Route
                  path="/transportadoras"
                  element={
                    <SoloAdministracion>
                      <TransportadorasPage />
                    </SoloAdministracion>
                  }
                />
                <Route path="*" element={<Navigate to="/" replace />} />
              </Route>
            </Routes>
          </ProtectedRoute>
        </ToastProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
