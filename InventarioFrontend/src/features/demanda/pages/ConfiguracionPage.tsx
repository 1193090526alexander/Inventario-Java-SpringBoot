import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { Table } from "../../../core/ui/Table";
import { Modal } from "../../../core/ui/Modal";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { metodoProduccionApi } from "../api/metodoProduccionApi";
import { configuracionEmpresaApi } from "../api/configuracionEmpresaApi";
import { estadoProcesoProduccionApi } from "../api/estadoProcesoProduccionApi";
import { tipoAnalisisApi } from "../api/tipoAnalisisApi";
import { tipoCultivoApi } from "../../tipocultivo/api/tipoCultivoApi";
import { IconBuilding } from "../../../core/ui/icons";
import { applyBrandColor, notifyBrandingChanged } from "../../../core/branding";
import type { ConfiguracionEmpresaDTO, EstadoProcesoProduccionDTO, MetodoProduccionDTO, TipoAnalisisDTO, TipoCultivoDTO } from "../../../core/api/types";

const TAMANO_MAXIMO_LOGO = 800 * 1024;

function leerImagenComoDataUrl(archivo: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const lector = new FileReader();
    lector.onload = () => resolve(lector.result as string);
    lector.onerror = () => reject(lector.error);
    lector.readAsDataURL(archivo);
  });
}

export function ConfiguracionPage() {
  const { isAdmin } = useAuth();

  return (
    <div>
      <PageHeader
        eyebrow="Empresa"
        title="Configuración"
        subtitle="Datos generales, parámetros y catálogos que se usan al crear y arrancar una producción."
      />

      <EmpresaCard isAdmin={isAdmin} />
      <LitrosCard isAdmin={isAdmin} />
      <MetodosProduccionCard isAdmin={isAdmin} />
      <FasesProcesoCard isAdmin={isAdmin} />
      <TiposAnalisisCard isAdmin={isAdmin} />
      <TiposCultivoCard isAdmin={isAdmin} />
    </div>
  );
}

function EmpresaCard({ isAdmin }: { isAdmin: boolean }) {
  const { notifySuccess, notifyError } = useToast();
  const [config, setConfig] = useState<ConfiguracionEmpresaDTO | null>(null);
  const [editando, setEditando] = useState(false);
  const [form, setForm] = useState<ConfiguracionEmpresaDTO | null>(null);
  const [guardando, setGuardando] = useState(false);

  const cargar = useCallback(() => {
    configuracionEmpresaApi
      .consultar()
      .then(setConfig)
      .catch((err) => notifyError(err, "No se pudo cargar la información de la empresa"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  function abrirEdicion() {
    if (!config) return;
    setForm(config);
    setEditando(true);
  }

  async function guardar() {
    if (!form) return;
    setGuardando(true);
    try {
      const mensaje = await configuracionEmpresaApi.actualizar(form);
      applyBrandColor(form.color);
      notifyBrandingChanged();
      notifySuccess(mensaje);
      setEditando(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo actualizar la información de la empresa");
    } finally {
      setGuardando(false);
    }
  }

  async function handleArchivoLogo(e: React.ChangeEvent<HTMLInputElement>) {
    const archivo = e.target.files?.[0];
    e.target.value = "";
    if (!archivo || !form) return;
    if (archivo.size > TAMANO_MAXIMO_LOGO) {
      notifyError(null, "La imagen es muy pesada, usa un archivo de máximo 800 KB");
      return;
    }
    const dataUrl = await leerImagenComoDataUrl(archivo);
    setForm({ ...form, logo: dataUrl });
  }

  return (
    <Card>
      <CardHeader
        title="Información de la empresa"
        subtitle="Logo, color de marca y datos de contacto que identifican a la empresa."
        actions={isAdmin ? <Button variant="secondary" onClick={abrirEdicion}>Editar</Button> : null}
      />
      {config === null ? (
        <LoadingScreen label="Cargando…" />
      ) : (
        <div className="d-flex flex-column gap-3">
          <div className="d-flex align-items-center gap-3">
            <div
              className="d-inline-flex align-items-center justify-content-center rounded-4 overflow-hidden"
              style={{ width: 48, height: 48, background: config.color || "var(--accent-soft)", flex: "none" }}
            >
              {config.logo ? (
                <img src={config.logo} alt="Logo de la empresa" style={{ width: "100%", height: "100%", objectFit: "cover" }} />
              ) : (
                <IconBuilding size={22} style={{ color: "#fff" }} />
              )}
            </div>
            <div>
              <p className="fw-semibold mb-0">{config.nombreempresa || "Sin nombre configurado"}</p>
              {config.nit ? <p className="mono text-secondary small mb-0">NIT {config.nit}</p> : null}
            </div>
          </div>
          <div className="row g-3">
            <div className="col-12 col-md-4">
              <p className="text-secondary small mb-0">Correo</p>
              <p className="mb-0">{config.correo || "—"}</p>
            </div>
            <div className="col-12 col-md-4">
              <p className="text-secondary small mb-0">Teléfono</p>
              <p className="mb-0">{config.telefono || "—"}</p>
            </div>
            <div className="col-12 col-md-4">
              <p className="text-secondary small mb-0">Dirección</p>
              <p className="mb-0">{config.direccion || "—"}</p>
            </div>
          </div>
          {config.descripcion ? <p className="text-secondary mb-0">{config.descripcion}</p> : null}
        </div>
      )}

      <Modal open={editando && form !== null} title="Editar información de la empresa" onClose={() => setEditando(false)}>
        {form ? (
          <div className="d-flex flex-column gap-3">
            <TextField
              label="Nombre de la empresa"
              maxLength={150}
              value={form.nombreempresa ?? ""}
              onChange={(e) => setForm({ ...form, nombreempresa: e.target.value })}
            />
            <div className="row g-3 align-items-end">
              <div className="col-8">
                <label className="d-block mb-0 w-100">
                  <span className="form-label small fw-semibold text-secondary-emphasis mb-1 d-block">Logo</span>
                  <input type="file" accept="image/*" className="form-control" onChange={handleArchivoLogo} />
                </label>
              </div>
              <div className="col-4">
                <TextField
                  label="Color de marca"
                  type="color"
                  value={form.color || "#5b4fd6"}
                  onChange={(e) => setForm({ ...form, color: e.target.value })}
                />
              </div>
            </div>
            {form.logo ? (
              <div className="d-flex align-items-center gap-3">
                <img
                  src={form.logo}
                  alt="Vista previa del logo"
                  className="rounded-3 border"
                  style={{ width: 56, height: 56, objectFit: "cover" }}
                />
                <Button type="button" variant="ghost" onClick={() => setForm({ ...form, logo: null })}>
                  Quitar logo
                </Button>
              </div>
            ) : null}
            <TextField
              label="NIT"
              maxLength={30}
              value={form.nit ?? ""}
              onChange={(e) => setForm({ ...form, nit: e.target.value })}
            />
            <TextField
              label="Correo"
              type="email"
              maxLength={150}
              value={form.correo ?? ""}
              onChange={(e) => setForm({ ...form, correo: e.target.value })}
            />
            <TextField
              label="Teléfono"
              maxLength={30}
              value={form.telefono ?? ""}
              onChange={(e) => setForm({ ...form, telefono: e.target.value })}
            />
            <TextField
              label="Dirección"
              maxLength={255}
              value={form.direccion ?? ""}
              onChange={(e) => setForm({ ...form, direccion: e.target.value })}
            />
            <TextField
              label="Descripción"
              maxLength={1000}
              value={form.descripcion ?? ""}
              onChange={(e) => setForm({ ...form, descripcion: e.target.value })}
            />
            <Button onClick={guardar} busy={guardando}>
              Guardar
            </Button>
          </div>
        ) : null}
      </Modal>
    </Card>
  );
}

function LitrosCard({ isAdmin }: { isAdmin: boolean }) {
  const { notifySuccess, notifyError } = useToast();
  const [config, setConfig] = useState<ConfiguracionEmpresaDTO | null>(null);
  const [editando, setEditando] = useState(false);
  const [valor, setValor] = useState(0);
  const [guardando, setGuardando] = useState(false);

  const cargar = useCallback(() => {
    configuracionEmpresaApi
      .consultar()
      .then(setConfig)
      .catch((err) => notifyError(err, "No se pudo cargar la configuración de litros"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  function abrirEdicion() {
    setValor(config?.litrosporlote ?? 0);
    setEditando(true);
  }

  async function guardar() {
    if (!config) return;
    setGuardando(true);
    try {
      const mensaje = await configuracionEmpresaApi.actualizar({ ...config, litrosporlote: valor });
      notifySuccess(mensaje);
      setEditando(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo actualizar la configuración de litros");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <Card>
      <CardHeader
        title="Litros procesados"
        subtitle="Cantidad de litros de referencia por lote de producción, a nivel de toda la empresa."
        actions={isAdmin ? <Button variant="secondary" onClick={abrirEdicion}>Editar</Button> : null}
      />
      {config === null ? (
        <LoadingScreen label="Cargando…" />
      ) : (
        <p className="h4 mb-0 mono">{config.litrosporlote} L</p>
      )}

      <Modal open={editando} title="Editar litros por lote" onClose={() => setEditando(false)}>
        <div className="d-flex flex-column gap-3">
          <TextField
            label="Litros por lote"
            type="number"
            min={0}
            value={valor}
            onChange={(e) => setValor(Number(e.target.value))}
          />
          <Button onClick={guardar} busy={guardando}>
            Guardar
          </Button>
        </div>
      </Modal>
    </Card>
  );
}

function MetodosProduccionCard({ isAdmin }: { isAdmin: boolean }) {
  const { notifySuccess, notifyError } = useToast();

  const [metodos, setMetodos] = useState<MetodoProduccionDTO[] | null>(null);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [nombre, setNombre] = useState("");
  const [guardando, setGuardando] = useState(false);

  const cargar = useCallback(() => {
    metodoProduccionApi
      .listar()
      .then(setMetodos)
      .catch((err) => notifyError(err, "No se pudieron cargar los métodos de producción"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setGuardando(true);
    try {
      const mensaje = await metodoProduccionApi.registrar(nombre.trim());
      notifySuccess(mensaje);
      setNombre("");
      setModalAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo registrar el método de producción");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <Card>
      <CardHeader
        title="Métodos de producción"
        subtitle={metodos ? `${metodos.length} en total` : undefined}
        actions={isAdmin ? <Button onClick={() => setModalAbierto(true)}>+ Agregar método</Button> : null}
      />
      {metodos === null ? (
        <LoadingScreen label="Cargando métodos…" />
      ) : metodos.length === 0 ? (
        <EmptyState title="Aún no hay métodos de producción" description="Registra el primer método para poder crear producciones desde la demanda." />
      ) : (
        <Table
          rowKey={(row) => row.idmetodoproduccion}
          rows={metodos}
          columns={[
            { header: "ID", render: (row) => <span className="mono">{row.idmetodoproduccion}</span> },
            { header: "Nombre", render: (row) => row.nombre },
          ]}
        />
      )}

      <Modal open={modalAbierto} title="Registrar método de producción" onClose={() => setModalAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <TextField
            label="Nombre del método"
            required
            minLength={2}
            maxLength={100}
            hint="El id se asigna automáticamente (L0, L1, …)."
            value={nombre}
            onChange={(e) => setNombre(e.target.value)}
          />
          <Button type="submit" busy={guardando} disabled={nombre.trim().length < 2}>
            Registrar método
          </Button>
        </form>
      </Modal>
    </Card>
  );
}

function FasesProcesoCard({ isAdmin }: { isAdmin: boolean }) {
  const { notifySuccess, notifyError } = useToast();

  const [fases, setFases] = useState<EstadoProcesoProduccionDTO[] | null>(null);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [convencion, setConvencion] = useState("");
  const [significado, setSignificado] = useState("");
  const [guardando, setGuardando] = useState(false);

  const cargar = useCallback(() => {
    estadoProcesoProduccionApi
      .listar()
      .then(setFases)
      .catch((err) => notifyError(err, "No se pudieron cargar las fases de proceso"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setGuardando(true);
    try {
      const mensaje = await estadoProcesoProduccionApi.registrar(convencion.trim(), significado.trim());
      notifySuccess(mensaje);
      setConvencion("");
      setSignificado("");
      setModalAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo registrar la fase de proceso");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <Card>
      <CardHeader
        title="Fases del proceso de producción"
        subtitle="Etapas físicas del proceso (ej. Inoculación, Fermentación); su convención se usa para armar el nombre del lote."
        actions={isAdmin ? <Button onClick={() => setModalAbierto(true)}>+ Agregar fase</Button> : null}
      />
      {fases === null ? (
        <LoadingScreen label="Cargando fases…" />
      ) : fases.length === 0 ? (
        <EmptyState title="Aún no hay fases de proceso" description="Registra la primera fase para poder iniciar producciones desde la demanda." />
      ) : (
        <Table
          rowKey={(row) => row.id}
          rows={fases}
          columns={[
            { header: "Convención", render: (row) => <span className="mono">{row.convencion}</span> },
            { header: "Significado", render: (row) => row.significado },
          ]}
        />
      )}

      <Modal open={modalAbierto} title="Registrar fase de proceso" onClose={() => setModalAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <TextField
            label="Convención"
            required
            maxLength={10}
            hint="Código corto, se usa en el nombre del lote."
            value={convencion}
            onChange={(e) => setConvencion(e.target.value)}
          />
          <TextField
            label="Significado"
            required
            value={significado}
            onChange={(e) => setSignificado(e.target.value)}
          />
          <Button type="submit" busy={guardando} disabled={convencion.trim().length === 0 || significado.trim().length === 0}>
            Registrar fase
          </Button>
        </form>
      </Modal>
    </Card>
  );
}

function TiposAnalisisCard({ isAdmin }: { isAdmin: boolean }) {
  const { notifySuccess, notifyError } = useToast();

  const [tipos, setTipos] = useState<TipoAnalisisDTO[] | null>(null);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [nombre, setNombre] = useState("");
  const [guardando, setGuardando] = useState(false);

  const cargar = useCallback(() => {
    tipoAnalisisApi
      .listar()
      .then(setTipos)
      .catch((err) => notifyError(err, "No se pudieron cargar los tipos de análisis"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setGuardando(true);
    try {
      const mensaje = await tipoAnalisisApi.registrar(nombre.trim());
      notifySuccess(mensaje);
      setNombre("");
      setModalAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo registrar el tipo de análisis");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <Card>
      <CardHeader
        title="Tipos de análisis de calidad"
        subtitle="Se eligen al registrar el análisis de un lote enviado a calidad."
        actions={isAdmin ? <Button onClick={() => setModalAbierto(true)}>+ Agregar tipo</Button> : null}
      />
      {tipos === null ? (
        <LoadingScreen label="Cargando tipos de análisis…" />
      ) : tipos.length === 0 ? (
        <EmptyState title="Aún no hay tipos de análisis" description="Registra el primer tipo para poder registrar análisis de calidad." />
      ) : (
        <Table
          rowKey={(row) => row.idtipoanalisis}
          rows={tipos}
          columns={[{ header: "Nombre", render: (row) => row.nombre }]}
        />
      )}

      <Modal open={modalAbierto} title="Registrar tipo de análisis" onClose={() => setModalAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <TextField
            label="Nombre del tipo de análisis"
            required
            minLength={2}
            maxLength={150}
            value={nombre}
            onChange={(e) => setNombre(e.target.value)}
          />
          <Button type="submit" busy={guardando} disabled={nombre.trim().length < 2}>
            Registrar tipo de análisis
          </Button>
        </form>
      </Modal>
    </Card>
  );
}

function TiposCultivoCard({ isAdmin }: { isAdmin: boolean }) {
  const { notifySuccess, notifyError } = useToast();

  const [tipos, setTipos] = useState<TipoCultivoDTO[] | null>(null);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [tipo, setTipo] = useState("");
  const [guardando, setGuardando] = useState(false);

  const cargar = useCallback(() => {
    tipoCultivoApi
      .listar()
      .then(setTipos)
      .catch((err) => notifyError(err, "No se pudieron cargar los tipos de cultivo"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setGuardando(true);
    try {
      const mensaje = await tipoCultivoApi.registrar(tipo.trim());
      notifySuccess(mensaje);
      setTipo("");
      setModalAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo registrar el tipo de cultivo");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <Card>
      <CardHeader
        title="Tipos de cultivo"
        subtitle="Se eligen al registrar un cliente (finca)."
        actions={isAdmin ? <Button onClick={() => setModalAbierto(true)}>+ Agregar tipo</Button> : null}
      />
      {tipos === null ? (
        <LoadingScreen label="Cargando tipos de cultivo…" />
      ) : tipos.length === 0 ? (
        <EmptyState title="Aún no hay tipos de cultivo" description="Registra el primer tipo para poder registrar clientes." />
      ) : (
        <Table
          rowKey={(row) => row.idtipocultivo}
          rows={tipos}
          columns={[{ header: "Tipo", render: (row) => row.tipo }]}
        />
      )}

      <Modal open={modalAbierto} title="Registrar tipo de cultivo" onClose={() => setModalAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <TextField
            label="Nombre del tipo de cultivo"
            required
            minLength={2}
            maxLength={100}
            value={tipo}
            onChange={(e) => setTipo(e.target.value)}
          />
          <Button type="submit" busy={guardando} disabled={tipo.trim().length < 2}>
            Registrar tipo de cultivo
          </Button>
        </form>
      </Modal>
    </Card>
  );
}
