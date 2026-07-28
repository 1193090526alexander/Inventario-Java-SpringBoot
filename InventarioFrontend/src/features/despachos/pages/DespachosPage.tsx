import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField, SelectField } from "../../../core/ui/Field";
import { Modal } from "../../../core/ui/Modal";
import { Table } from "../../../core/ui/Table";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { RowActionsMenu, type RowActionItem } from "../../../core/ui/RowActionsMenu";
import { IconCheckCircle, IconTruck, IconAlertCircle } from "../../../core/ui/icons";
import { despachosApi } from "../api/despachosApi";
import { empleadosApi } from "../../empleados/api/empleadosApi";
import { EstadoDespachoBadge } from "../components/EstadoDespachoBadge";
import { DespachoDetalleModal } from "../components/DespachoDetalleModal";
import { ValidarDespachoModal } from "../components/ValidarDespachoModal";
import { AsignarTransporteModal } from "../components/AsignarTransporteModal";
import type { DespachoDTO, EmpleadoResumenDTO } from "../../../core/api/types";

const ESTADOS_CANCELABLES = new Set(["BORRADOR", "EN_PREPARACION", "EN_VALIDACION"]);

const CAMPOS_INICIALES = {
  fechaestimada: "",
  idresponsable: "",
};

export function DespachosPage() {
  const { notifySuccess, notifyError } = useToast();
  const { username } = useAuth();

  const [despachos, setDespachos] = useState<DespachoDTO[] | null>(null);
  const [empleados, setEmpleados] = useState<EmpleadoResumenDTO[]>([]);
  const [modalNuevoAbierto, setModalNuevoAbierto] = useState(false);
  const [campos, setCampos] = useState(CAMPOS_INICIALES);
  const [guardando, setGuardando] = useState(false);
  const [idespachoAbierto, setIdespachoAbierto] = useState<string | null>(null);
  const [despachoAValidar, setDespachoAValidar] = useState<DespachoDTO | null>(null);
  const [idespachoATransporte, setIdespachoATransporte] = useState<string | null>(null);
  const [cancelando, setCancelando] = useState<string | null>(null);

  const cargar = useCallback(() => {
    despachosApi
      .listar()
      .then((lista) => setDespachos(lista.slice().sort((a, b) => b.fechacreacion.localeCompare(a.fechacreacion))))
      .catch((err) => notifyError(err, "No se pudieron cargar los despachos"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
    empleadosApi.listar().then(setEmpleados).catch(() => setEmpleados([]));
  }, [cargar]);

  const camposCompletos = campos.fechaestimada && campos.idresponsable;

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!camposCompletos) return;
    setGuardando(true);
    try {
      const mensaje = await despachosApi.crear(campos);
      notifySuccess(mensaje);
      setCampos(CAMPOS_INICIALES);
      setModalNuevoAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo crear el despacho");
    } finally {
      setGuardando(false);
    }
  }

  async function handleCancelar(idespacho: string) {
    if (!window.confirm("¿Cancelar este despacho? Esta acción no se puede deshacer.")) return;
    setCancelando(idespacho);
    try {
      const mensaje = await despachosApi.cancelar(idespacho);
      notifySuccess(mensaje);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo cancelar el despacho");
    } finally {
      setCancelando(null);
    }
  }

  function accionesPara(row: DespachoDTO): RowActionItem[] {
    const items: RowActionItem[] = [
      { key: "detalle", label: "Ver detalle", onClick: () => setIdespachoAbierto(row.idespacho) },
    ];
    if (row.estado === "EN_VALIDACION") {
      items.push({ key: "validar", label: "Validar", icon: <IconCheckCircle size={16} />, onClick: () => setDespachoAValidar(row) });
    }
    if (ESTADOS_CANCELABLES.has(row.estado)) {
      items.push({ key: "cancelar", label: "Cancelar despacho", icon: <IconAlertCircle size={16} />, onClick: () => handleCancelar(row.idespacho) });
    }
    return items;
  }

  return (
    <div>
      <PageHeader
        eyebrow="Despachos"
        title="Despachos"
        subtitle="Prepara, valida y despacha pedidos que ya están 100% disponibles en el Kardex."
        actions={<Button onClick={() => setModalNuevoAbierto(true)}>+ Nuevo despacho</Button>}
      />

      <Card>
        <CardHeader title="Todos los despachos" subtitle={despachos ? `${despachos.length} en total` : undefined} />
        {despachos === null ? (
          <LoadingScreen label="Cargando despachos…" />
        ) : despachos.length === 0 ? (
          <EmptyState title="Aún no hay despachos registrados" description="Usa «+ Nuevo despacho» para crear el primero." />
        ) : (
          <Table
            rowKey={(row) => row.idespacho}
            rows={despachos}
            columns={[
              {
                header: "Id",
                render: (row) => (
                  <button type="button" className="btn btn-link p-0 mono" onClick={() => setIdespachoAbierto(row.idespacho)}>
                    {row.idespacho}
                  </button>
                ),
              },
              { header: "Pedido", render: (row) => row.idpedido ?? "—" },
              { header: "Cliente", render: (row) => row.nombreCliente ?? "—" },
              { header: "Estado", render: (row) => <EstadoDespachoBadge estado={row.estado} /> },
              { header: "Fecha estimada", render: (row) => new Date(row.fechaestimada).toLocaleDateString() },
              { header: "Responsable", render: (row) => row.idresponsable },
              {
                header: "",
                render: (row) =>
                  row.estado === "LISTO_PARA_ENVIAR" ? (
                    <button
                      type="button"
                      className="btn btn-sm btn-link text-body p-1"
                      aria-label="Asignar transportadora y despachar"
                      title="Asignar transportadora y despachar"
                      onClick={() => setIdespachoATransporte(row.idespacho)}
                    >
                      <IconTruck size={17} />
                    </button>
                  ) : null,
              },
              { header: "", render: (row) => <RowActionsMenu items={accionesPara(row)} busy={cancelando === row.idespacho} /> },
            ]}
          />
        )}
      </Card>

      <Modal open={modalNuevoAbierto} title="Nuevo despacho" onClose={() => setModalNuevoAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <p className="small text-muted mb-0">
            La dirección de envío se toma automáticamente de la sede del pedido cuando lo agregues, en el siguiente paso.
          </p>
          <SelectField label="Responsable del despacho" required value={campos.idresponsable} onChange={(e) => setCampos((c) => ({ ...c, idresponsable: e.target.value }))}>
            <option value="">Selecciona…</option>
            {empleados.map((emp) => (
              <option key={emp.correo} value={emp.correo}>
                {emp.nombreCompleto} ({emp.correo})
              </option>
            ))}
          </SelectField>
          <TextField
            label="Fecha estimada de despacho"
            type="date"
            required
            value={campos.fechaestimada}
            onChange={(e) => setCampos((c) => ({ ...c, fechaestimada: e.target.value }))}
          />
          <Button type="submit" busy={guardando} disabled={!camposCompletos}>
            Crear despacho
          </Button>
        </form>
      </Modal>

      <DespachoDetalleModal
        idespacho={idespachoAbierto}
        onClose={() => setIdespachoAbierto(null)}
        onCambio={() => {
          cargar();
        }}
      />

      <ValidarDespachoModal
        despacho={despachoAValidar}
        usuarioActual={username}
        onClose={() => setDespachoAValidar(null)}
        onListo={(mensaje) => {
          notifySuccess(mensaje);
          cargar();
        }}
      />

      <AsignarTransporteModal
        idespacho={idespachoATransporte}
        onClose={() => setIdespachoATransporte(null)}
        onListo={(mensaje) => {
          notifySuccess(mensaje);
          cargar();
        }}
      />
    </div>
  );
}
