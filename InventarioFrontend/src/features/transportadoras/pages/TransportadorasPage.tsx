import { useCallback, useEffect, useState } from "react";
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
import { RowActionsMenu, type RowActionItem } from "../../../core/ui/RowActionsMenu";
import { DepartamentoSelect } from "../../departamentos/components/DepartamentoSelect";
import { MunicipioSelect } from "../../municipios/components/MunicipioSelect";
import { transportadorasApi } from "../api/transportadorasApi";
import type { EmpresaTransportadoraDTO, SedeTransportadoraDTO } from "../../../core/api/types";

const CAMPOS_INICIALES = { nombre: "", nit: "", telefono: "", correo: "" };
const CAMPOS_SEDE_INICIALES = { nombresede: "", direccion: "", telefono: "", personacontacto: "" };

function AccionesTransportadora({ onVerSedes }: { onVerSedes: () => void }) {
  const items: RowActionItem[] = [{ key: "sedes", label: "Ver / agregar sedes", onClick: onVerSedes }];
  return <RowActionsMenu items={items} />;
}

export function TransportadorasPage() {
  const { notifySuccess, notifyError } = useToast();

  const [transportadoras, setTransportadoras] = useState<EmpresaTransportadoraDTO[] | null>(null);
  const [modalNuevaAbierto, setModalNuevaAbierto] = useState(false);
  const [campos, setCampos] = useState(CAMPOS_INICIALES);
  const [guardando, setGuardando] = useState(false);

  const [transportadoraSedes, setTransportadoraSedes] = useState<EmpresaTransportadoraDTO | null>(null);
  const [sedes, setSedes] = useState<SedeTransportadoraDTO[] | null>(null);
  const [camposSede, setCamposSede] = useState(CAMPOS_SEDE_INICIALES);
  const [idDepartamento, setIdDepartamento] = useState("");
  const [idMunicipio, setIdMunicipio] = useState("");
  const [guardandoSede, setGuardandoSede] = useState(false);

  const cargar = useCallback(() => {
    transportadorasApi
      .listar()
      .then(setTransportadoras)
      .catch((err) => notifyError(err, "No se pudieron cargar las transportadoras"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const camposCompletos = campos.nombre.trim() && campos.nit.trim() && campos.telefono.trim();

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!camposCompletos) return;
    setGuardando(true);
    try {
      const mensaje = await transportadorasApi.registrar({ ...campos, activa: true, sedes: [] });
      notifySuccess(mensaje);
      setCampos(CAMPOS_INICIALES);
      setModalNuevaAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo registrar la transportadora");
    } finally {
      setGuardando(false);
    }
  }

  function abrirSedes(transportadora: EmpresaTransportadoraDTO) {
    setTransportadoraSedes(transportadora);
    setSedes(null);
    transportadorasApi
      .listarSedes(transportadora.idempresatransportadora!)
      .then(setSedes)
      .catch((err) => notifyError(err, "No se pudieron cargar las sedes"));
  }

  const camposSedeCompletos = camposSede.nombresede.trim() && camposSede.direccion.trim() && idMunicipio;

  async function handleSubmitSede(e: React.FormEvent) {
    e.preventDefault();
    if (!camposSedeCompletos || !transportadoraSedes) return;
    setGuardandoSede(true);
    try {
      const mensaje = await transportadorasApi.registrarSede(transportadoraSedes.idempresatransportadora!, {
        ...camposSede,
        municipio: { idmunicipio: idMunicipio, nombre: "" },
        activa: true,
      });
      notifySuccess(mensaje);
      setCamposSede(CAMPOS_SEDE_INICIALES);
      setIdDepartamento("");
      setIdMunicipio("");
      abrirSedes(transportadoraSedes);
    } catch (err) {
      notifyError(err, "No se pudo registrar la sede");
    } finally {
      setGuardandoSede(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="Despachos"
        title="Transportadoras"
        subtitle="Empresas transportadoras y sus sedes, para asignarlas al confirmar un despacho."
        actions={<Button onClick={() => setModalNuevaAbierto(true)}>+ Nueva transportadora</Button>}
      />

      <Card>
        <CardHeader title="Transportadoras registradas" subtitle={transportadoras ? `${transportadoras.length} en total` : undefined} />
        {transportadoras === null ? (
          <LoadingScreen label="Cargando transportadoras…" />
        ) : transportadoras.length === 0 ? (
          <EmptyState title="Aún no hay transportadoras registradas" description="Usa «+ Nueva transportadora» para dar de alta la primera." />
        ) : (
          <Table
            rowKey={(row) => row.idempresatransportadora!}
            rows={transportadoras}
            columns={[
              { header: "Nombre", render: (row) => row.nombre },
              { header: "NIT", render: (row) => row.nit, mono: true },
              { header: "Teléfono", render: (row) => row.telefono, mono: true },
              { header: "Correo", render: (row) => row.correo ?? "—" },
              { header: "Estado", render: (row) => <Badge tone={row.activa ? "success" : "neutral"}>{row.activa ? "Activa" : "Inactiva"}</Badge> },
              { header: "", render: (row) => <AccionesTransportadora onVerSedes={() => abrirSedes(row)} /> },
            ]}
          />
        )}
      </Card>

      <Modal open={modalNuevaAbierto} title="Nueva transportadora" onClose={() => setModalNuevaAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <TextField label="Nombre" required placeholder="Envíos Rápidos S.A.S." value={campos.nombre} onChange={(e) => setCampos((c) => ({ ...c, nombre: e.target.value }))} />
          <TextField label="NIT" required placeholder="900123456-1" value={campos.nit} onChange={(e) => setCampos((c) => ({ ...c, nit: e.target.value }))} />
          <TextField label="Teléfono" required placeholder="3001234567" value={campos.telefono} onChange={(e) => setCampos((c) => ({ ...c, telefono: e.target.value }))} />
          <TextField label="Correo" type="email" placeholder="contacto@enviosrapidos.com" value={campos.correo} onChange={(e) => setCampos((c) => ({ ...c, correo: e.target.value }))} />
          <Button type="submit" busy={guardando} disabled={!camposCompletos}>
            Registrar transportadora
          </Button>
        </form>
      </Modal>

      <Modal open={transportadoraSedes !== null} title={`Sedes de ${transportadoraSedes?.nombre ?? ""}`} onClose={() => setTransportadoraSedes(null)} size="lg">
        <div className="d-flex flex-column gap-4">
          {sedes === null ? (
            <LoadingScreen label="Cargando sedes…" />
          ) : sedes.length === 0 ? (
            <EmptyState title="Esta transportadora no tiene sedes todavía" />
          ) : (
            <Table
              rowKey={(row) => row.idsedetransportadora!}
              rows={sedes}
              columns={[
                { header: "Sede", render: (row) => row.nombresede },
                { header: "Dirección", render: (row) => row.direccion },
                { header: "Ciudad", render: (row) => `${row.municipio.nombre}, ${row.municipio.departamento?.nombre ?? ""}` },
                { header: "Teléfono", render: (row) => row.telefono ?? "—", mono: true },
                { header: "Contacto", render: (row) => row.personacontacto ?? "—" },
              ]}
            />
          )}

          <hr className="my-1" />
          <p className="small fw-semibold text-secondary-emphasis mb-0">Agregar sede</p>
          <form onSubmit={handleSubmitSede} className="d-flex flex-column gap-3">
            <TextField label="Nombre de la sede" required placeholder="Sede Bogotá" value={camposSede.nombresede} onChange={(e) => setCamposSede((c) => ({ ...c, nombresede: e.target.value }))} />
            <TextField label="Dirección" required placeholder="Cra 45 # 12-30" value={camposSede.direccion} onChange={(e) => setCamposSede((c) => ({ ...c, direccion: e.target.value }))} />
            <div className="row g-3">
              <div className="col-6">
                <DepartamentoSelect
                  value={idDepartamento}
                  onChange={(v) => {
                    setIdDepartamento(v);
                    setIdMunicipio(""); // el municipio elegido puede no pertenecer al nuevo departamento
                  }}
                />
              </div>
              <div className="col-6">
                <MunicipioSelect value={idMunicipio} onChange={setIdMunicipio} idDepartamento={idDepartamento || undefined} />
              </div>
            </div>
            <div className="row g-3">
              <div className="col-6">
                <TextField label="Teléfono" placeholder="6011234567" value={camposSede.telefono} onChange={(e) => setCamposSede((c) => ({ ...c, telefono: e.target.value }))} />
              </div>
              <div className="col-6">
                <TextField label="Persona de contacto" placeholder="Juan Pérez" value={camposSede.personacontacto} onChange={(e) => setCamposSede((c) => ({ ...c, personacontacto: e.target.value }))} />
              </div>
            </div>
            <Button type="submit" busy={guardandoSede} disabled={!camposSedeCompletos}>
              Agregar sede
            </Button>
          </form>
        </div>
      </Modal>
    </div>
  );
}
