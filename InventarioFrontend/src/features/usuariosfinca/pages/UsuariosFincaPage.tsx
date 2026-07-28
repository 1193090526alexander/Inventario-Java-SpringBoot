import { useCallback, useEffect, useMemo, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { Modal } from "../../../core/ui/Modal";
import { Table } from "../../../core/ui/Table";
import { Badge } from "../../../core/ui/Badge";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { ClienteSelect } from "../../clientes/components/ClienteSelect";
import { clientesApi } from "../../clientes/api/clientesApi";
import { usuariosFincaApi } from "../api/usuariosFincaApi";
import type { UsuarioFincaResumenDTO } from "../../../core/api/types";

const CAMPOS_INICIALES = {
  nombreCompleto: "",
  cedula: "",
  telefono: "",
  correo: "",
  contrasena: "",
};

interface FilaUsuarioFinca extends UsuarioFincaResumenDTO {
  finca: string;
}

export function UsuariosFincaPage() {
  const { isAdmin } = useAuth();
  const { notifySuccess, notifyError } = useToast();

  const [modalAbierto, setModalAbierto] = useState(false);
  const [idcliente, setIdcliente] = useState("");
  const [campos, setCampos] = useState(CAMPOS_INICIALES);
  const [guardando, setGuardando] = useState(false);

  const [usuarios, setUsuarios] = useState<FilaUsuarioFinca[] | null>(null);
  const [busqueda, setBusqueda] = useState("");

  const cargarTodos = useCallback(() => {
    setUsuarios(null);
    clientesApi
      .listar()
      .then(async (clientes) => {
        const porFinca = await Promise.all(
          clientes.map(async (cliente) => {
            const lista = await usuariosFincaApi.listarPorCliente(cliente.idcliente).catch(() => []);
            return lista.map((u) => ({ ...u, finca: cliente.finca }));
          }),
        );
        setUsuarios(porFinca.flat());
      })
      .catch((err) => {
        notifyError(err, "No se pudieron cargar los usuarios de finca");
        setUsuarios([]);
      });
  }, [notifyError]);

  useEffect(() => {
    if (isAdmin) cargarTodos();
  }, [isAdmin, cargarTodos]);

  const usuariosFiltrados = useMemo(() => {
    const termino = busqueda.trim().toLowerCase();
    if (!termino || !usuarios) return usuarios ?? [];
    return usuarios.filter((u) =>
      [u.finca, u.nombreCompleto, u.correo, u.cedula].some((campo) => campo.toLowerCase().includes(termino)),
    );
  }, [usuarios, busqueda]);

  if (!isAdmin) {
    return (
      <div>
        <PageHeader eyebrow="Clientes" title="Usuarios de finca" />
        <EmptyState title="Solo un ADMIN puede crear usuarios de finca" />
      </div>
    );
  }

  const camposCompletos =
    idcliente &&
    campos.nombreCompleto.trim().split(/\s+/).length >= 2 &&
    campos.cedula.trim() &&
    campos.telefono.trim() &&
    campos.correo.trim() &&
    campos.contrasena.length >= 8;

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!camposCompletos) return;
    setGuardando(true);
    try {
      const mensaje = await usuariosFincaApi.registrar({ idcliente, ...campos });
      notifySuccess(mensaje);
      setCampos(CAMPOS_INICIALES);
      setIdcliente("");
      setModalAbierto(false);
      cargarTodos();
    } catch (err) {
      notifyError(err, "No se pudo registrar el usuario de la finca");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="Clientes"
        title="Usuarios de finca"
        subtitle="Crea la cuenta con la que una persona de la finca inicia sesión con rol CLIENTE — solo podrá ver y pedir para esta finca."
        actions={<Button onClick={() => setModalAbierto(true)}>+ Crear usuario</Button>}
      />

      <Card>
        <CardHeader
          title="Todas las cuentas de finca"
          subtitle={usuarios ? `${usuarios.length} en total` : undefined}
          actions={
            <div style={{ width: 280 }}>
              <TextField
                label=""
                placeholder="Buscar por finca, nombre, correo o cédula…"
                value={busqueda}
                onChange={(e) => setBusqueda(e.target.value)}
              />
            </div>
          }
        />
        {usuarios === null ? (
          <LoadingScreen label="Cargando usuarios de finca…" />
        ) : usuarios.length === 0 ? (
          <EmptyState
            title="No hay usuarios de finca registrados"
            description="Usa «+ Crear usuario» para dar de alta la primera cuenta."
          />
        ) : usuariosFiltrados.length === 0 ? (
          <EmptyState title="Sin resultados" description="Ningún usuario coincide con la búsqueda." />
        ) : (
          <Table
            rowKey={(row) => `${row.finca}-${row.correo}`}
            rows={usuariosFiltrados}
            columns={[
              { header: "Finca", render: (row) => row.finca },
              { header: "Nombre", render: (row) => row.nombreCompleto },
              { header: "Cédula", render: (row) => row.cedula, mono: true },
              { header: "Teléfono", render: (row) => row.telefono, mono: true },
              { header: "Correo", render: (row) => row.correo },
              {
                header: "Estado",
                render: (row) => <Badge tone={row.activo ? "success" : "neutral"}>{row.activo ? "Activo" : "Inactivo"}</Badge>,
              },
            ]}
          />
        )}
      </Card>

      <Modal open={modalAbierto} title="Nuevo usuario de finca" onClose={() => setModalAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <ClienteSelect value={idcliente} onChange={(id) => setIdcliente(id)} />
          <TextField
            label="Nombre completo"
            required
            placeholder="María Fernanda Ríos"
            hint="Nombre y al menos un apellido"
            value={campos.nombreCompleto}
            onChange={(e) => setCampos((c) => ({ ...c, nombreCompleto: e.target.value }))}
          />
          <TextField
            label="Cédula"
            required
            placeholder="1098765432"
            value={campos.cedula}
            onChange={(e) => setCampos((c) => ({ ...c, cedula: e.target.value }))}
          />
          <TextField
            label="Teléfono"
            required
            placeholder="3001234567"
            value={campos.telefono}
            onChange={(e) => setCampos((c) => ({ ...c, telefono: e.target.value }))}
          />
          <TextField
            label="Correo"
            type="email"
            required
            placeholder="maria@fincaelparaiso.com"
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
          <Button type="submit" busy={guardando} disabled={!camposCompletos}>
            Crear usuario
          </Button>
        </form>
      </Modal>
    </div>
  );
}
