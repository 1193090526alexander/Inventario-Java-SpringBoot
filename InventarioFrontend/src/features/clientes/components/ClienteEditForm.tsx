import { useEffect, useState } from "react";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { Checkbox } from "../../../core/ui/Checkbox";
import { Badge } from "../../../core/ui/Badge";
import { Table } from "../../../core/ui/Table";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { MunicipioSelect } from "../../municipios/components/MunicipioSelect";
import { TipoCultivoSelect } from "../../tipocultivo/components/TipoCultivoSelect";
import { usuariosFincaApi } from "../../usuariosfinca/api/usuariosFincaApi";
import { clientesApi } from "../api/clientesApi";
import type { ClienteDTO, UsuarioFincaResumenDTO } from "../../../core/api/types";

function aFechaInput(valor?: string | null): string {
  return valor ? valor.slice(0, 10) : "";
}

function Seccion({ titulo, children }: { titulo: string; children: React.ReactNode }) {
  return (
    <div className="d-flex flex-column gap-3">
      <p
        className="text-uppercase text-secondary fw-semibold mb-0"
        style={{ fontSize: "0.72rem", letterSpacing: "0.06em" }}
      >
        {titulo}
      </p>
      <div className="row g-3">{children}</div>
    </div>
  );
}

export function ClienteEditForm({ cliente, onGuardado }: { cliente: ClienteDTO; onGuardado: () => void }) {
  const { notifySuccess, notifyError } = useToast();

  const [form, setForm] = useState(cliente);
  const [guardando, setGuardando] = useState(false);
  const [cambiandoBloqueo, setCambiandoBloqueo] = useState(false);
  const [usuarios, setUsuarios] = useState<UsuarioFincaResumenDTO[] | null>(null);

  useEffect(() => {
    setForm(cliente);
    setUsuarios(null);
    usuariosFincaApi
      .listarPorCliente(cliente.idcliente)
      .then(setUsuarios)
      .catch((err) => notifyError(err, "No se pudieron cargar los usuarios de la finca"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [cliente.idcliente]);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setGuardando(true);
    try {
      const mensaje = await clientesApi.actualizar(cliente.idcliente, form);
      notifySuccess(mensaje);
      onGuardado();
    } catch (err) {
      notifyError(err, "No se pudo actualizar el cliente");
    } finally {
      setGuardando(false);
    }
  }

  async function handleBloqueoCartera() {
    setCambiandoBloqueo(true);
    try {
      const mensaje = await clientesApi.cambiarBloqueoCartera(cliente.idcliente, !form.bloqueo_cartera);
      notifySuccess(mensaje);
      setForm((f) => ({ ...f, bloqueo_cartera: !f.bloqueo_cartera }));
      onGuardado();
    } catch (err) {
      notifyError(err, "No se pudo cambiar el bloqueo de cartera");
    } finally {
      setCambiandoBloqueo(false);
    }
  }

  return (
    <div className="d-flex flex-column gap-4">
      <Card>
        <CardHeader
          title="Datos de la finca"
          subtitle={`NIT ${form.nit}`}
          actions={
            <div className="d-flex align-items-center gap-2 flex-wrap justify-content-end">
              <Badge tone={form.estado ? "success" : "critical"}>{form.estado ? "Activo" : "Inactivo"}</Badge>
              <Badge tone={form.bloqueo_cartera ? "critical" : "neutral"}>
                {form.bloqueo_cartera ? "Cartera bloqueada" : "Cartera al día"}
              </Badge>
              <Button
                type="button"
                variant={form.bloqueo_cartera ? "secondary" : "danger"}
                busy={cambiandoBloqueo}
                onClick={handleBloqueoCartera}
              >
                {form.bloqueo_cartera ? "Desbloquear cartera" : "Bloquear cartera"}
              </Button>
            </div>
          }
        />
        {form.bloqueo_cartera ? (
          <p className="text-danger small mb-3">Mientras esté bloqueada, ningún usuario de esta finca puede iniciar sesión.</p>
        ) : null}

        <form onSubmit={handleSubmit} className="d-flex flex-column gap-4">
          <Seccion titulo="Identificación">
            <div className="col-md-6">
              <TextField label="Finca" required value={form.finca} onChange={(e) => setForm((f) => ({ ...f, finca: e.target.value }))} />
            </div>
            <div className="col-md-6">
              <TextField label="NIT" required value={form.nit} onChange={(e) => setForm((f) => ({ ...f, nit: e.target.value }))} />
            </div>
            <div className="col-md-6">
              <TextField
                label="Representante legal"
                required
                value={form.representantelegal}
                onChange={(e) => setForm((f) => ({ ...f, representantelegal: e.target.value }))}
              />
            </div>
            <div className="col-md-6">
              <TextField
                label="Documento representante"
                required
                value={form.documentorepresentante}
                onChange={(e) => setForm((f) => ({ ...f, documentorepresentante: e.target.value }))}
              />
            </div>
          </Seccion>

          <Seccion titulo="Contacto">
            <div className="col-md-6">
              <TextField label="Contacto" required value={form.contacto} onChange={(e) => setForm((f) => ({ ...f, contacto: e.target.value }))} />
            </div>
            <div className="col-md-6">
              <TextField label="Email" type="email" required value={form.email} onChange={(e) => setForm((f) => ({ ...f, email: e.target.value }))} />
            </div>
            <div className="col-md-6">
              <TextField
                label="Correo representante legal"
                type="email"
                required
                value={form.correorepresentantelegal}
                onChange={(e) => setForm((f) => ({ ...f, correorepresentantelegal: e.target.value }))}
              />
            </div>
            <div className="col-md-6">
              <MunicipioSelect
                value={form.municipio?.idmunicipio ?? ""}
                onChange={(idmunicipio) => setForm((f) => ({ ...f, municipio: { ...f.municipio, idmunicipio } as ClienteDTO["municipio"] }))}
              />
            </div>
            <div className="col-12">
              <TextField label="Dirección" required value={form.direccion} onChange={(e) => setForm((f) => ({ ...f, direccion: e.target.value }))} />
            </div>
          </Seccion>

          <Seccion titulo="Contrato">
            <div className="col-md-6">
              <TextField
                label="Fecha inicio de contrato"
                type="date"
                required
                value={aFechaInput(form.fechainiciocontrato)}
                onChange={(e) => setForm((f) => ({ ...f, fechainiciocontrato: e.target.value }))}
              />
            </div>
            <div className="col-md-6">
              <TextField
                label="Fecha inicio de producción"
                type="date"
                value={aFechaInput(form.fechainicioproduccion)}
                onChange={(e) => setForm((f) => ({ ...f, fechainicioproduccion: e.target.value }))}
              />
            </div>
            <div className="col-md-6">
              <TipoCultivoSelect
                value={form.tipoCultivo?.idtipocultivo ?? ""}
                onChange={(idtipocultivo) => setForm((f) => ({ ...f, tipoCultivo: { ...f.tipoCultivo, idtipocultivo } as ClienteDTO["tipoCultivo"] }))}
              />
            </div>
            <div className="col-md-6 d-flex flex-column gap-2 justify-content-end">
              <Checkbox
                label="Contrato vigente"
                checked={form.contratovigente}
                onChange={(e) => setForm((f) => ({ ...f, contratovigente: e.target.checked }))}
              />
              <Checkbox label="Activo" checked={form.estado} onChange={(e) => setForm((f) => ({ ...f, estado: e.target.checked }))} />
            </div>
          </Seccion>

          <div>
            <Button type="submit" busy={guardando}>
              Guardar cambios
            </Button>
          </div>
        </form>
      </Card>

      <Card>
        <CardHeader title="Usuarios de esta finca" subtitle="Cuentas con rol CLIENTE que inician sesión para esta finca" />
        {usuarios === null ? (
          <LoadingScreen label="Cargando usuarios…" />
        ) : usuarios.length === 0 ? (
          <EmptyState title="Esta finca todavía no tiene usuarios" description="Créalos desde “Usuarios de finca”." />
        ) : (
          <Table
            rowKey={(row) => row.correo}
            rows={usuarios}
            columns={[
              { header: "Nombre", render: (row) => row.nombreCompleto },
              { header: "Correo", render: (row) => row.correo },
              { header: "Cédula", render: (row) => row.cedula, mono: true },
              { header: "Teléfono", render: (row) => row.telefono, mono: true },
              {
                header: "Acceso",
                render: (row) => <Badge tone={row.activo ? "success" : "critical"}>{row.activo ? "Habilitado" : "Bloqueado"}</Badge>,
              },
            ]}
          />
        )}
      </Card>
    </div>
  );
}
