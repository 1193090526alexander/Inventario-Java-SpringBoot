import { useCallback, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { Table } from "../../../core/ui/Table";
import { Badge } from "../../../core/ui/Badge";
import { Modal } from "../../../core/ui/Modal";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { ClienteSelect } from "../../clientes/components/ClienteSelect";
import { MunicipioSelect } from "../../municipios/components/MunicipioSelect";
import { sedesApi } from "../api/sedesApi";
import type { SedeDTO } from "../../../core/api/types";

const CAMPOS_INICIALES = {
  nombresede: "",
  idmunicipio: "",
  direccion: "",
  referenciaespecifica: "",
  nombrecontacto: "",
  telefonocontacto: "",
  correocontacto: "",
};

export function SedesPage() {
  const { isAdmin } = useAuth();
  const { notifySuccess, notifyError } = useToast();

  const [idcliente, setIdcliente] = useState("");
  const [sedes, setSedes] = useState<SedeDTO[] | null>(null);
  const [cargandoSedes, setCargandoSedes] = useState(false);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [campos, setCampos] = useState(CAMPOS_INICIALES);
  const [guardando, setGuardando] = useState(false);

  const cargarSedes = useCallback(
    (cliente: string) => {
      if (!cliente) {
        setSedes(null);
        return;
      }
      setCargandoSedes(true);
      sedesApi
        .listarPorCliente(cliente)
        .then(setSedes)
        .catch((err) => notifyError(err, "No se pudieron cargar las sedes"))
        .finally(() => setCargandoSedes(false));
    },
    [notifyError],
  );

  function handleClienteChange(id: string) {
    setIdcliente(id);
    cargarSedes(id);
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!idcliente) return;
    setGuardando(true);
    try {
      const mensaje = await sedesApi.registrar({ ...campos, idcliente });
      notifySuccess(mensaje);
      setCampos(CAMPOS_INICIALES);
      setModalAbierto(false);
      cargarSedes(idcliente);
    } catch (err) {
      notifyError(err, "No se pudo registrar la sede");
    } finally {
      setGuardando(false);
    }
  }

  const camposCompletos =
    campos.nombresede.trim() &&
    campos.idmunicipio &&
    campos.direccion.trim() &&
    campos.nombrecontacto.trim() &&
    campos.telefonocontacto.trim() &&
    campos.correocontacto.trim();

  return (
    <div>
      <PageHeader
        eyebrow="Clientes"
        title="Sedes"
        subtitle="Cada cliente tiene una sede principal automática. Aquí adicionas sedes extra buscando primero al cliente."
      />

      <div className="row g-4">
        <div className="col-12 col-xl-4">
          <Card>
            <CardHeader title="Buscar cliente" />
            <ClienteSelect value={idcliente} onChange={(id) => handleClienteChange(id)} />
          </Card>
        </div>

        <div className="col-12 col-xl-8">
          <Card>
            <CardHeader
              title="Sedes del cliente"
              subtitle={sedes ? `${sedes.length} en total` : undefined}
              actions={
                isAdmin ? (
                  <Button onClick={() => setModalAbierto(true)} disabled={!idcliente} title={idcliente ? undefined : "Selecciona un cliente primero"}>
                    + Agregar sede
                  </Button>
                ) : null
              }
            />
            {!idcliente ? (
              <EmptyState title="Selecciona un cliente" description="Elige un cliente para ver sus sedes registradas." />
            ) : cargandoSedes ? (
              <LoadingScreen label="Cargando sedes…" />
            ) : sedes && sedes.length === 0 ? (
              <EmptyState title="Este cliente aún no tiene sedes adicionales" />
            ) : (
              <Table
                rowKey={(row) => row.idsede}
                rows={sedes ?? []}
                columns={[
                  {
                    header: "Sede",
                    render: (row) => (
                      <span className="d-flex align-items-center gap-2">
                        {row.nombresede}
                        {row.principal ? <Badge tone="gold">Principal</Badge> : null}
                      </span>
                    ),
                  },
                  { header: "Municipio", render: (row) => row.municipio?.nombre ?? "—" },
                  { header: "Dirección", render: (row) => row.direccion },
                  { header: "Contacto", render: (row) => row.nombrecontacto },
                ]}
              />
            )}
          </Card>
        </div>
      </div>

      <Modal open={modalAbierto} title="Adicionar sede" onClose={() => setModalAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <TextField
            label="Nombre de la sede"
            required
            value={campos.nombresede}
            onChange={(e) => setCampos((c) => ({ ...c, nombresede: e.target.value }))}
            placeholder="Sede Norte"
          />
          <MunicipioSelect value={campos.idmunicipio} onChange={(id) => setCampos((c) => ({ ...c, idmunicipio: id }))} />
          <TextField
            label="Dirección"
            required
            value={campos.direccion}
            onChange={(e) => setCampos((c) => ({ ...c, direccion: e.target.value }))}
            placeholder="Calle 45 # 12-30"
          />
          <TextField
            label="Referencia específica"
            value={campos.referenciaespecifica}
            onChange={(e) => setCampos((c) => ({ ...c, referenciaespecifica: e.target.value }))}
            placeholder="Frente al parque principal"
          />
          <TextField
            label="Nombre del contacto"
            required
            value={campos.nombrecontacto}
            onChange={(e) => setCampos((c) => ({ ...c, nombrecontacto: e.target.value }))}
            placeholder="Carlos Ramírez"
          />
          <TextField
            label="Teléfono del contacto"
            required
            value={campos.telefonocontacto}
            onChange={(e) => setCampos((c) => ({ ...c, telefonocontacto: e.target.value }))}
            placeholder="3001234567"
          />
          <TextField
            label="Correo del contacto"
            type="email"
            required
            value={campos.correocontacto}
            onChange={(e) => setCampos((c) => ({ ...c, correocontacto: e.target.value }))}
            placeholder="carlos@correo.com"
          />
          <Button type="submit" busy={guardando} disabled={!idcliente || !camposCompletos}>
            Adicionar sede
          </Button>
        </form>
      </Modal>
    </div>
  );
}
