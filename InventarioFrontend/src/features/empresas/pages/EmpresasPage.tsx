import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { Checkbox } from "../../../core/ui/Checkbox";
import { Modal } from "../../../core/ui/Modal";
import { Table } from "../../../core/ui/Table";
import { Badge } from "../../../core/ui/Badge";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { RowActionsMenu, type RowActionItem } from "../../../core/ui/RowActionsMenu";
import { NAV_GROUPS } from "../../../app/navConfig";
import { empresasApi } from "../api/empresasApi";
import type { EmpresaDTO } from "../../../core/api/types";

const MODULOS_DISPONIBLES = NAV_GROUPS.map((g) => g.label);

const CAMPOS_INICIALES = {
  nombreEmpresa: "",
  nombreCompletoAdmin: "",
  correoAdmin: "",
  contrasenaAdmin: "",
};

function ModulosChecklist({ seleccionados, onChange }: { seleccionados: string[]; onChange: (modulos: string[]) => void }) {
  function alternar(modulo: string) {
    if (seleccionados.includes(modulo)) {
      onChange(seleccionados.filter((m) => m !== modulo));
    } else {
      onChange([...seleccionados, modulo]);
    }
  }

  return (
    <div>
      <span className="form-label small fw-semibold text-secondary-emphasis mb-1 d-block">Módulos habilitados</span>
      <div className="row g-2">
        {MODULOS_DISPONIBLES.map((modulo) => (
          <div className="col-6" key={modulo}>
            <Checkbox label={modulo} checked={seleccionados.includes(modulo)} onChange={() => alternar(modulo)} />
          </div>
        ))}
      </div>
    </div>
  );
}

function AccionesMenu({
  empresa,
  onEditarModulos,
  onCambiarEstado,
}: {
  empresa: EmpresaDTO;
  onEditarModulos: () => void;
  onCambiarEstado: () => void;
}) {
  const items: RowActionItem[] = [
    { key: "editar-modulos", label: "Editar módulos", onClick: onEditarModulos },
    { key: "cambiar-estado", label: empresa.activo ? "Desactivar" : "Activar", onClick: onCambiarEstado },
  ];
  return <RowActionsMenu items={items} />;
}

export function EmpresasPage() {
  const { notifySuccess, notifyError } = useToast();

  const [empresas, setEmpresas] = useState<EmpresaDTO[] | null>(null);

  const [modalNuevaAbierto, setModalNuevaAbierto] = useState(false);
  const [campos, setCampos] = useState(CAMPOS_INICIALES);
  const [modulosNueva, setModulosNueva] = useState<string[]>([]);
  const [guardando, setGuardando] = useState(false);

  const [empresaEditando, setEmpresaEditando] = useState<EmpresaDTO | null>(null);
  const [modulosEditando, setModulosEditando] = useState<string[]>([]);
  const [guardandoModulos, setGuardandoModulos] = useState(false);

  const [cambiandoEstado, setCambiandoEstado] = useState<string | null>(null);

  const cargar = useCallback(() => {
    empresasApi
      .listar()
      .then(setEmpresas)
      .catch((err) => notifyError(err, "No se pudieron cargar las empresas"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const camposCompletos =
    campos.nombreEmpresa.trim() &&
    modulosNueva.length > 0 &&
    campos.nombreCompletoAdmin.trim() &&
    campos.correoAdmin.trim() &&
    campos.contrasenaAdmin.length >= 8;

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!camposCompletos) return;
    setGuardando(true);
    try {
      const mensaje = await empresasApi.registrar({ ...campos, modulos: modulosNueva });
      notifySuccess(mensaje);
      setCampos(CAMPOS_INICIALES);
      setModulosNueva([]);
      setModalNuevaAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo registrar la empresa");
    } finally {
      setGuardando(false);
    }
  }

  function abrirEdicionModulos(empresa: EmpresaDTO) {
    setEmpresaEditando(empresa);
    setModulosEditando(empresa.modulos);
  }

  async function guardarModulos(e: React.FormEvent) {
    e.preventDefault();
    if (!empresaEditando || modulosEditando.length === 0) return;
    setGuardandoModulos(true);
    try {
      const mensaje = await empresasApi.actualizarModulos(empresaEditando.idempresa, modulosEditando);
      notifySuccess(mensaje);
      setEmpresaEditando(null);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo actualizar los módulos de la empresa");
    } finally {
      setGuardandoModulos(false);
    }
  }

  async function alternarEstado(empresa: EmpresaDTO) {
    setCambiandoEstado(empresa.idempresa);
    try {
      const mensaje = await empresasApi.cambiarEstado(empresa.idempresa, !empresa.activo);
      notifySuccess(mensaje);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo cambiar el estado de la empresa");
    } finally {
      setCambiandoEstado(null);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="Plataforma"
        title="Empresas"
        subtitle="Registra empresas clientes de HEXORA y decide qué módulos puede usar cada una."
        actions={<Button onClick={() => setModalNuevaAbierto(true)}>+ Nueva empresa</Button>}
      />

      <Card>
        <CardHeader title="Empresas registradas" subtitle={empresas ? `${empresas.length} en total` : undefined} />
        {empresas === null ? (
          <LoadingScreen label="Cargando empresas…" />
        ) : empresas.length === 0 ? (
          <EmptyState title="Aún no hay empresas registradas" description="Usa «+ Nueva empresa» para dar de alta la primera." />
        ) : (
          <Table
            rowKey={(row) => row.idempresa}
            rows={empresas}
            columns={[
              { header: "Nombre", render: (row) => row.nombre },
              {
                header: "Módulos",
                render: (row) => (
                  <div className="d-flex flex-wrap gap-1">
                    {row.modulos.map((m) => (
                      <Badge key={m} tone="accent">
                        {m}
                      </Badge>
                    ))}
                  </div>
                ),
              },
              {
                header: "Estado",
                render: (row) => <Badge tone={row.activo ? "success" : "neutral"}>{row.activo ? "Activa" : "Inactiva"}</Badge>,
              },
              {
                header: "",
                render: (row) =>
                  cambiandoEstado === row.idempresa ? (
                    <span className="spinner-border spinner-border-sm" aria-hidden="true" />
                  ) : (
                    <AccionesMenu
                      empresa={row}
                      onEditarModulos={() => abrirEdicionModulos(row)}
                      onCambiarEstado={() => alternarEstado(row)}
                    />
                  ),
              },
            ]}
          />
        )}
      </Card>

      <Modal open={modalNuevaAbierto} title="Nueva empresa" onClose={() => setModalNuevaAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <TextField
            label="Nombre de la empresa"
            required
            placeholder="Finca El Paraíso S.A.S."
            value={campos.nombreEmpresa}
            onChange={(e) => setCampos((c) => ({ ...c, nombreEmpresa: e.target.value }))}
          />
          <ModulosChecklist seleccionados={modulosNueva} onChange={setModulosNueva} />
          <hr className="my-1" />
          <p className="small fw-semibold text-secondary-emphasis mb-0">Primer administrador de la empresa</p>
          <TextField
            label="Nombre completo"
            required
            placeholder="María Fernanda Ríos"
            value={campos.nombreCompletoAdmin}
            onChange={(e) => setCampos((c) => ({ ...c, nombreCompletoAdmin: e.target.value }))}
          />
          <TextField
            label="Correo"
            type="email"
            required
            placeholder="admin@finca.com"
            hint="Será su usuario para iniciar sesión"
            value={campos.correoAdmin}
            onChange={(e) => setCampos((c) => ({ ...c, correoAdmin: e.target.value }))}
          />
          <TextField
            label="Contraseña"
            type="password"
            required
            minLength={8}
            hint="Mínimo 8 caracteres"
            value={campos.contrasenaAdmin}
            onChange={(e) => setCampos((c) => ({ ...c, contrasenaAdmin: e.target.value }))}
          />
          <Button type="submit" busy={guardando} disabled={!camposCompletos}>
            Registrar empresa
          </Button>
        </form>
      </Modal>

      <Modal
        open={empresaEditando !== null}
        title={`Módulos de ${empresaEditando?.nombre ?? ""}`}
        onClose={() => setEmpresaEditando(null)}
      >
        <form onSubmit={guardarModulos} className="d-flex flex-column gap-3">
          <ModulosChecklist seleccionados={modulosEditando} onChange={setModulosEditando} />
          <Button type="submit" busy={guardandoModulos} disabled={modulosEditando.length === 0}>
            Guardar módulos
          </Button>
        </form>
      </Modal>
    </div>
  );
}
