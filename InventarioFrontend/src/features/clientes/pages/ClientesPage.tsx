import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { Table } from "../../../core/ui/Table";
import { Badge } from "../../../core/ui/Badge";
import { Modal } from "../../../core/ui/Modal";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { clientesApi } from "../api/clientesApi";
import { ClienteEditForm } from "../components/ClienteEditForm";
import { ClienteCreateForm } from "../components/ClienteCreateForm";
import type { ClienteDTO } from "../../../core/api/types";

export function ClientesPage() {
  const { isAdmin } = useAuth();
  const { notifyError } = useToast();

  const [clientes, setClientes] = useState<ClienteDTO[] | null>(null);
  const [idSeleccionado, setIdSeleccionado] = useState<string | null>(null);
  const [modalNuevoAbierto, setModalNuevoAbierto] = useState(false);

  const cargar = useCallback(() => {
    clientesApi
      .listar()
      .then(setClientes)
      .catch((err) => notifyError(err, "No se pudieron cargar los clientes"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const seleccionado = clientes?.find((c) => c.idcliente === idSeleccionado) ?? null;

  return (
    <div>
      <PageHeader eyebrow="Clientes" title="Clientes" subtitle="Consulta y edita la información de cada finca." />

      <Card>
        <CardHeader
          title="Todas las fincas"
          subtitle={clientes ? `${clientes.length} en total` : undefined}
          actions={isAdmin ? <Button onClick={() => setModalNuevoAbierto(true)}>+ Agregar cliente</Button> : null}
        />
        {clientes === null ? (
          <LoadingScreen label="Cargando clientes…" />
        ) : clientes.length === 0 ? (
          <EmptyState title="No hay clientes registrados" />
        ) : (
          <Table
            rowKey={(row) => row.idcliente}
            rows={clientes}
            columns={[
              {
                header: "Finca",
                render: (row) => (
                  <button
                    type="button"
                    onClick={() => setIdSeleccionado(row.idcliente)}
                    className="btn btn-link p-0 text-decoration-none d-flex align-items-center gap-2 text-start"
                  >
                    <span
                      className="d-inline-flex align-items-center justify-content-center rounded-circle fw-semibold flex-shrink-0"
                      style={{ width: 30, height: 30, fontSize: "0.72rem", background: "var(--accent-soft)", color: "var(--accent-strong)" }}
                    >
                      {row.finca.slice(0, 2).toUpperCase()}
                    </span>
                    <span className="fw-medium text-body">{row.finca}</span>
                  </button>
                ),
              },
              { header: "NIT", render: (row) => row.nit, mono: true },
              {
                header: "Estado",
                render: (row) => <Badge tone={row.estado ? "success" : "critical"}>{row.estado ? "Activo" : "Inactivo"}</Badge>,
              },
              {
                header: "Cartera",
                render: (row) => (
                  <Badge tone={row.bloqueo_cartera ? "critical" : "neutral"}>{row.bloqueo_cartera ? "Bloqueada" : "Al día"}</Badge>
                ),
              },
            ]}
          />
        )}
      </Card>

      <Modal open={seleccionado !== null} title={seleccionado?.finca ?? ""} onClose={() => setIdSeleccionado(null)} size="xl">
        {seleccionado ? <ClienteEditForm cliente={seleccionado} onGuardado={cargar} /> : null}
      </Modal>

      <Modal open={modalNuevoAbierto} title="Registrar cliente" onClose={() => setModalNuevoAbierto(false)} size="xl">
        <ClienteCreateForm
          onCreado={() => {
            setModalNuevoAbierto(false);
            cargar();
          }}
        />
      </Modal>
    </div>
  );
}
