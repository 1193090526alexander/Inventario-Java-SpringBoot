import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField, SelectField } from "../../../core/ui/Field";
import { Modal } from "../../../core/ui/Modal";
import { Table } from "../../../core/ui/Table";
import { Badge } from "../../../core/ui/Badge";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { empleadosApi } from "../api/empleadosApi";
import type { EmpleadoResumenDTO, RolEmpleado } from "../../../core/api/types";

const CAMPOS_INICIALES = {
  nombreCompleto: "",
  correo: "",
  contrasena: "",
  rol: "USUARIO" as RolEmpleado,
};

const ROL_LABEL: Record<string, string> = {
  ADMIN: "Administrador",
  USUARIO: "Usuario (solo lectura)",
  PRODUCCION: "Producción",
  CALIDAD: "Calidad",
};

const ROL_TONE: Record<string, "accent" | "success" | "neutral" | "info"> = {
  ADMIN: "accent",
  USUARIO: "neutral",
  PRODUCCION: "info",
  CALIDAD: "success",
};

export function EmpleadosPage() {
  const { isAdmin } = useAuth();
  const { notifySuccess, notifyError } = useToast();

  const [modalAbierto, setModalAbierto] = useState(false);
  const [campos, setCampos] = useState(CAMPOS_INICIALES);
  const [guardando, setGuardando] = useState(false);

  const [empleados, setEmpleados] = useState<EmpleadoResumenDTO[] | null>(null);
  const [busqueda, setBusqueda] = useState("");

  const cargar = useCallback(() => {
    setEmpleados(null);
    empleadosApi
      .listar()
      .then(setEmpleados)
      .catch((err) => {
        notifyError(err, "No se pudieron cargar los empleados");
        setEmpleados([]);
      });
  }, [notifyError]);

  useEffect(() => {
    if (isAdmin) cargar();
  }, [isAdmin, cargar]);

  const empleadosFiltrados = (empleados ?? []).filter((e) => {
    const termino = busqueda.trim().toLowerCase();
    if (!termino) return true;
    return [e.nombreCompleto, e.correo, e.rol ?? ""].some((campo) => campo.toLowerCase().includes(termino));
  });

  if (!isAdmin) {
    return (
      <div>
        <PageHeader eyebrow="Empresa" title="Empleados" />
        <EmptyState title="Solo un ADMIN puede crear empleados" />
      </div>
    );
  }

  const camposCompletos =
    campos.nombreCompleto.trim().split(/\s+/).length >= 2 && campos.correo.trim() && campos.contrasena.length >= 8 && campos.rol;

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!camposCompletos) return;
    setGuardando(true);
    try {
      const mensaje = await empleadosApi.registrar(campos);
      notifySuccess(mensaje);
      setCampos(CAMPOS_INICIALES);
      setModalAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo registrar el empleado");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="Empresa"
        title="Empleados"
        subtitle="Crea las cuentas con las que tu equipo inicia sesión. Cada rol solo ve y puede trabajar en su propio módulo."
        actions={<Button onClick={() => setModalAbierto(true)}>+ Crear empleado</Button>}
      />

      <Card>
        <CardHeader
          title="Todos los empleados"
          subtitle={empleados ? `${empleados.length} en total` : undefined}
          actions={
            <div style={{ width: 280 }}>
              <TextField
                label=""
                placeholder="Buscar por nombre, correo o rol…"
                value={busqueda}
                onChange={(e) => setBusqueda(e.target.value)}
              />
            </div>
          }
        />
        {empleados === null ? (
          <LoadingScreen label="Cargando empleados…" />
        ) : empleados.length === 0 ? (
          <EmptyState title="Aún no hay empleados registrados" description="Usa «+ Crear empleado» para dar de alta el primero." />
        ) : empleadosFiltrados.length === 0 ? (
          <EmptyState title="Sin resultados" description="Ningún empleado coincide con la búsqueda." />
        ) : (
          <Table
            rowKey={(row) => row.correo}
            rows={empleadosFiltrados}
            columns={[
              { header: "Nombre", render: (row) => row.nombreCompleto },
              { header: "Correo", render: (row) => row.correo },
              {
                header: "Rol",
                render: (row) =>
                  row.rol ? <Badge tone={ROL_TONE[row.rol] ?? "neutral"}>{ROL_LABEL[row.rol] ?? row.rol}</Badge> : <span className="text-muted">—</span>,
              },
              {
                header: "Estado",
                render: (row) => <Badge tone={row.activo ? "success" : "neutral"}>{row.activo ? "Activo" : "Inactivo"}</Badge>,
              },
            ]}
          />
        )}
      </Card>

      <Modal open={modalAbierto} title="Nuevo empleado" onClose={() => setModalAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <TextField
            label="Nombre completo"
            required
            placeholder="Carlos Andrés Muñoz"
            hint="Nombre y al menos un apellido"
            value={campos.nombreCompleto}
            onChange={(e) => setCampos((c) => ({ ...c, nombreCompleto: e.target.value }))}
          />
          <TextField
            label="Correo"
            type="email"
            required
            placeholder="carlos@tuempresa.com"
            hint="Será su usuario para iniciar sesión"
            value={campos.correo}
            onChange={(e) => setCampos((c) => ({ ...c, correo: e.target.value }))}
          />
          <TextField
            label="Contraseña"
            type="password"
            required
            minLength={8}
            hint="Mínimo 8 caracteres"
            value={campos.contrasena}
            onChange={(e) => setCampos((c) => ({ ...c, contrasena: e.target.value }))}
          />
          <SelectField
            label="Rol"
            required
            hint="Define qué puede ver y hacer en la aplicación"
            value={campos.rol}
            onChange={(e) => setCampos((c) => ({ ...c, rol: e.target.value as RolEmpleado }))}
          >
            <option value="USUARIO">Usuario — ve toda la app en solo lectura</option>
            <option value="PRODUCCION">Producción — asigna personas en Demanda y ejecuta Producción</option>
            <option value="CALIDAD">Calidad — registra/evalúa análisis y ve el Kardex</option>
          </SelectField>
          <Button type="submit" busy={guardando} disabled={!camposCompletos}>
            Crear empleado
          </Button>
        </form>
      </Modal>
    </div>
  );
}
