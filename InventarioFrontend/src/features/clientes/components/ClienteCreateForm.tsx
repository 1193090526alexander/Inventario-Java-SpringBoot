import { useState } from "react";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { useToast } from "../../../core/ui/ToastProvider";
import { MunicipioSelect } from "../../municipios/components/MunicipioSelect";
import { TipoCultivoSelect } from "../../tipocultivo/components/TipoCultivoSelect";
import { clientesApi } from "../api/clientesApi";
import type { ClienteDTO } from "../../../core/api/types";

const VACIO: Omit<ClienteDTO, "idcliente"> = {
  finca: "",
  nit: "",
  contacto: "",
  email: "",
  representantelegal: "",
  correorepresentantelegal: "",
  documentorepresentante: "",
  municipio: undefined,
  direccion: "",
  fechainiciocontrato: "",
  fechainicioproduccion: null,
  tipoCultivo: undefined,
  contratovigente: true,
  estado: true,
  bloqueo_cartera: false,
};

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

export function ClienteCreateForm({ onCreado }: { onCreado: () => void }) {
  const { notifySuccess, notifyError } = useToast();
  const [form, setForm] = useState(VACIO);
  const [guardando, setGuardando] = useState(false);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setGuardando(true);
    try {
      const mensaje = await clientesApi.registrar(form);
      notifySuccess(mensaje);
      setForm(VACIO);
      onCreado();
    } catch (err) {
      notifyError(err, "No se pudo registrar el cliente");
    } finally {
      setGuardando(false);
    }
  }

  return (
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
            value={form.fechainiciocontrato}
            onChange={(e) => setForm((f) => ({ ...f, fechainiciocontrato: e.target.value }))}
          />
        </div>
        <div className="col-md-6">
          <TextField
            label="Fecha inicio de producción"
            type="date"
            value={form.fechainicioproduccion ?? ""}
            onChange={(e) => setForm((f) => ({ ...f, fechainicioproduccion: e.target.value || null }))}
          />
        </div>
        <div className="col-md-6">
          <TipoCultivoSelect
            value={form.tipoCultivo?.idtipocultivo ?? ""}
            onChange={(idtipocultivo) => setForm((f) => ({ ...f, tipoCultivo: { ...f.tipoCultivo, idtipocultivo } as ClienteDTO["tipoCultivo"] }))}
          />
        </div>
      </Seccion>

      <div>
        <Button type="submit" busy={guardando}>
          Registrar cliente
        </Button>
      </div>
    </form>
  );
}
