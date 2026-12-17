import { Fragment, useCallback, useEffect, useMemo, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { Badge } from "../../../core/ui/Badge";
import { Modal } from "../../../core/ui/Modal";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { SelectField, TextField } from "../../../core/ui/Field";
import { useToast } from "../../../core/ui/ToastProvider";
import { RowActionsMenu, type RowActionItem } from "../../../core/ui/RowActionsMenu";
import { IconChevron, IconPlay } from "../../../core/ui/icons";
import { clientesApi } from "../../clientes/api/clientesApi";
import { produccionApi } from "../api/produccionApi";
import { profesionalApi } from "../api/profesionalApi";
import { estadoProcesoProduccionApi } from "../api/estadoProcesoProduccionApi";
import { metodoProduccionApi } from "../api/metodoProduccionApi";
import type { ClienteDTO, EstadoProcesoProduccionDTO, MetodoProduccionDTO, ProduccionDTO, ProfesionalDTO } from "../../../core/api/types";

const TONE_BY_ESTADO: Record<string, "warning" | "accent" | "success" | "critical"> = {
  SIN_INICIAR: "warning",
  EN_PROCESO: "accent",
  TERMINADA: "success",
  CANCELADA: "critical",
};

const ESTADOS_PRODUCCION = ["SIN_INICIAR", "EN_PROCESO", "TERMINADA", "CANCELADA"] as const;

const FILTROS_VACIOS = { estado: "", idcepa: "", idprofesional: "" };

export function ProduccionPage() {
  const { notifySuccess, notifyError } = useToast();
  const [producciones, setProducciones] = useState<ProduccionDTO[] | null>(null);
  const [clientes, setClientes] = useState<ClienteDTO[]>([]);
  const [profesionales, setProfesionales] = useState<ProfesionalDTO[]>([]);
  const [cargando, setCargando] = useState(false);
  const [expandida, setExpandida] = useState<string | null>(null);
  const [seleccionIniciar, setSeleccionIniciar] = useState<ProduccionDTO | null>(null);
  const [seleccionFinalizar, setSeleccionFinalizar] = useState<ProduccionDTO | null>(null);
  const [filtros, setFiltros] = useState(FILTROS_VACIOS);

  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      const [todasProducciones, todosClientes, todosProfesionales] = await Promise.all([
        produccionApi.listar(),
        clientesApi.listar(),
        profesionalApi.listar(),
      ]);
      setProducciones(todasProducciones);
      setClientes(todosClientes);
      setProfesionales(todosProfesionales);
    } catch (err) {
      notifyError(err, "No se pudieron cargar las producciones");
    } finally {
      setCargando(false);
    }
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const nombreFinca = useMemo(() => {
    const mapa = new Map(clientes.map((c) => [c.idcliente, c.finca]));
    return (idcliente: string) => mapa.get(idcliente) ?? idcliente.slice(0, 8);
  }, [clientes]);

  const nombreProfesional = useMemo(() => {
    const mapa = new Map(profesionales.map((p) => [p.id, p.nombreCompleto || p.correo]));
    return (idprofesional: string) => mapa.get(idprofesional) ?? idprofesional.slice(0, 8);
  }, [profesionales]);

  // Cepas presentes en las órdenes cargadas, con su especie, para poblar el filtro.
  const cepasDisponibles = useMemo(() => {
    const mapa = new Map<string, string>();
    for (const p of producciones ?? []) {
      if (!mapa.has(p.cepa.idcepa)) {
        mapa.set(p.cepa.idcepa, p.cepa.especie?.nombre ?? "");
      }
    }
    return [...mapa.entries()]
      .map(([idcepa, especie]) => ({ idcepa, especie }))
      .sort((a, b) => a.idcepa.localeCompare(b.idcepa));
  }, [producciones]);

  // Profesionales que de verdad tienen alguna orden asignada (evita listar el catálogo completo si nadie los usa aún).
  const profesionalesConOrdenes = useMemo(() => {
    const ids = new Set((producciones ?? []).map((p) => p.idprofesional));
    return profesionales.filter((prof) => ids.has(prof.id));
  }, [producciones, profesionales]);

  // Se ordena por fecha de ingreso a producción, la más reciente primero,
  // para que "la última que entró a producción" quede siempre arriba;
  // las que aún no han iniciado (sin fecha) quedan al final.
  const produccionesFiltradas = useMemo(() => {
    return (producciones ?? [])
      .filter((p) => !filtros.estado || p.estadoProduccion.nombre === filtros.estado)
      .filter((p) => !filtros.idcepa || p.cepa.idcepa === filtros.idcepa)
      .filter((p) => !filtros.idprofesional || p.idprofesional === filtros.idprofesional)
      .sort((a, b) => {
        if (!a.fechainicioproceso && !b.fechainicioproceso) return 0;
        if (!a.fechainicioproceso) return 1;
        if (!b.fechainicioproceso) return -1;
        return new Date(b.fechainicioproceso).getTime() - new Date(a.fechainicioproceso).getTime();
      });
  }, [producciones, filtros]);

  const hayFiltrosActivos = filtros.estado !== "" || filtros.idcepa !== "" || filtros.idprofesional !== "";

  function handleLimpiarFiltros() {
    setFiltros(FILTROS_VACIOS);
  }

  async function handleCancelar(idop: string) {
    try {
      const mensaje = await produccionApi.cambiarEstado(idop, "CANCELADA");
      notifySuccess(mensaje);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo cancelar la producción");
    }
  }

  async function handleEnviarACalidad(idop: string) {
    try {
      const mensaje = await produccionApi.enviarACalidad(idop);
      notifySuccess(mensaje);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo enviar a calidad la producción");
    }
  }

  return (
    <div>
      <PageHeader eyebrow="Producción" title="Producción" subtitle="Órdenes de producción generadas desde la demanda y su avance." />

      <Card>
        <CardHeader title="Filtros" />
        <div className="row g-3 align-items-end">
          <div className="col-12 col-sm-6 col-lg-3">
            <SelectField label="Estado" value={filtros.estado} onChange={(e) => setFiltros((f) => ({ ...f, estado: e.target.value }))}>
              <option value="">Todos</option>
              {ESTADOS_PRODUCCION.map((estado) => (
                <option key={estado} value={estado}>
                  {estado}
                </option>
              ))}
            </SelectField>
          </div>
          <div className="col-12 col-sm-6 col-lg-3">
            <SelectField label="Cepa" value={filtros.idcepa} onChange={(e) => setFiltros((f) => ({ ...f, idcepa: e.target.value }))}>
              <option value="">Todas</option>
              {cepasDisponibles.map((c) => (
                <option key={c.idcepa} value={c.idcepa}>
                  {c.idcepa}
                  {c.especie ? ` — ${c.especie}` : ""}
                </option>
              ))}
            </SelectField>
          </div>
          <div className="col-12 col-sm-6 col-lg-3">
            <SelectField
              label="Profesional"
              value={filtros.idprofesional}
              onChange={(e) => setFiltros((f) => ({ ...f, idprofesional: e.target.value }))}
            >
              <option value="">Todos</option>
              {profesionalesConOrdenes.map((prof) => (
                <option key={prof.id} value={prof.id}>
                  {prof.nombreCompleto || prof.correo}
                </option>
              ))}
            </SelectField>
          </div>
          <div className="col-12 col-sm-6 col-lg-3">
            <Button type="button" variant="ghost" onClick={handleLimpiarFiltros} disabled={!hayFiltrosActivos}>
              Limpiar filtros
            </Button>
          </div>
        </div>
      </Card>

      <Card className="mt-4">
        <CardHeader
          title="Órdenes de producción"
          subtitle={
            producciones
              ? `${produccionesFiltradas.length} de ${producciones.length} orden${producciones.length === 1 ? "" : "es"}${hayFiltrosActivos ? " (filtradas)" : ""}`
              : undefined
          }
        />
        {cargando ? (
          <LoadingScreen label="Cargando producciones…" />
        ) : !producciones || producciones.length === 0 ? (
          <EmptyState title="No hay producciones" description="Todavía no se ha creado ninguna orden de producción." />
        ) : produccionesFiltradas.length === 0 ? (
          <EmptyState title="Sin resultados" description="Ningún lote coincide con los filtros seleccionados." />
        ) : (
          <div className="table-card table-responsive">
            <table className="table table-hover align-middle mb-0 app-table">
              <thead>
                <tr>
                  <th style={{ width: 32 }} />
                  <th>OP</th>
                  <th>Lote</th>
                  <th>Cepa</th>
                  <th>Profesional</th>
                  <th>Método</th>
                  <th>Fecha ingreso a producción</th>
                  <th>Estado</th>
                  <th style={{ width: 48 }} />
                </tr>
              </thead>
              <tbody>
                {produccionesFiltradas.map((p) => {
                  const abierta = expandida === p.idop;
                  return (
                    <Fragment key={p.idop}>
                      <tr>
                        <td>
                          <button
                            type="button"
                            className="btn btn-sm btn-link text-body p-0"
                            aria-expanded={abierta}
                            aria-label="Ver líneas"
                            onClick={() => setExpandida(abierta ? null : p.idop)}
                          >
                            <IconChevron
                              size={14}
                              style={{ transform: abierta ? "rotate(90deg)" : "rotate(0deg)", transition: "transform 0.15s ease" }}
                            />
                          </button>
                        </td>
                        <td className="mono">{p.idop}</td>
                        <td className="mono">{p.lote ?? "Sin asignar"}</td>
                        <td>{p.cepa.idcepa}</td>
                        <td>{nombreProfesional(p.idprofesional)}</td>
                        <td>{p.metodoProduccion?.nombre ?? "—"}</td>
                        <td className="mono">
                          {p.fechainicioproceso ? new Date(p.fechainicioproceso).toLocaleString("es-CO") : "—"}
                        </td>
                        <td>
                          <Badge tone={TONE_BY_ESTADO[p.estadoProduccion.nombre] ?? "neutral"}>{p.estadoProduccion.nombre}</Badge>
                        </td>
                        <td>
                          <AccionesMenu
                            produccion={p}
                            onIniciar={() => setSeleccionIniciar(p)}
                            onFinalizar={() => setSeleccionFinalizar(p)}
                            onCancelar={() => handleCancelar(p.idop)}
                            onEnviarACalidad={() => handleEnviarACalidad(p.idop)}
                          />
                        </td>
                      </tr>
                      {abierta ? (
                        <tr>
                          <td colSpan={9} className="bg-body-tertiary">
                            <DetalleProduccion produccion={p} nombreFinca={nombreFinca} />
                          </td>
                        </tr>
                      ) : null}
                    </Fragment>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      {seleccionIniciar ? (
        <IniciarProduccionModal produccion={seleccionIniciar} onClose={() => setSeleccionIniciar(null)} onCambio={cargar} />
      ) : null}

      {seleccionFinalizar ? (
        <FinalizarProduccionModal produccion={seleccionFinalizar} onClose={() => setSeleccionFinalizar(null)} onCambio={cargar} />
      ) : null}
    </div>
  );
}

function AccionesMenu({
  produccion,
  onIniciar,
  onFinalizar,
  onCancelar,
  onEnviarACalidad,
}: {
  produccion: ProduccionDTO;
  onIniciar: () => void;
  onFinalizar: () => void;
  onCancelar: () => void;
  onEnviarACalidad: () => void;
}) {
  const estado = produccion.estadoProduccion.nombre;
  const items: RowActionItem[] = [];

  if (estado === "SIN_INICIAR") {
    items.push({ key: "iniciar", label: "Iniciar producción", icon: <IconPlay size={14} />, onClick: onIniciar });
    items.push({ key: "cancelar", label: "Cancelar", onClick: onCancelar });
  } else if (estado === "EN_PROCESO") {
    items.push({ key: "finalizar", label: "Finalizar producción", onClick: onFinalizar });
    items.push({ key: "cancelar", label: "Cancelar", onClick: onCancelar });
  } else if (estado === "TERMINADA" && !produccion.enviadoACalidad) {
    items.push({ key: "enviar-calidad", label: "Enviar a calidad", onClick: onEnviarACalidad });
  }

  return <RowActionsMenu items={items} />;
}

/** Desglose línea por línea de una OP, mostrado dentro de la fila expandida:
 * qué pedido/cliente aportó cuánto, y la cantidad de relleno (sin cliente
 * ni pedido) calculada al armar la producción, si la hubo. */
function DetalleProduccion({ produccion, nombreFinca }: { produccion: ProduccionDTO; nombreFinca: (idcliente: string) => string }) {
  const lineasConPedido = produccion.detalles.filter((d) => d.iddetalle !== null);
  const lineasRelleno = produccion.detalles.filter((d) => d.iddetalle === null);
  const total = produccion.detalles.reduce((acc, d) => acc + d.cantidad, 0);

  return (
    <div className="d-flex flex-column gap-3 py-2">
      <div className="d-flex flex-wrap gap-4">
        {produccion.estadoProcesoProduccion ? (
          <span className="small">
            <span className="text-secondary">Fase: </span>
            <span className="mono">{produccion.estadoProcesoProduccion.convencion}</span> — {produccion.estadoProcesoProduccion.significado}
          </span>
        ) : null}
        <span className="small">
          <span className="text-secondary">Inicio: </span>
          {produccion.fechainicioproceso ? new Date(produccion.fechainicioproceso).toLocaleString("es-CO") : "—"}
        </span>
        <span className="small">
          <span className="text-secondary">Fin: </span>
          {produccion.fechafinproceso ? new Date(produccion.fechafinproceso).toLocaleString("es-CO") : "—"}
        </span>
        <span className="small">
          <span className="text-secondary">Vencimiento: </span>
          {produccion.fechavencimiento ? new Date(produccion.fechavencimiento).toLocaleDateString("es-CO") : "—"}
        </span>
      </div>

      {produccion.detalles.length > 0 ? (
        <table className="table table-sm mb-0 app-table">
          <thead>
            <tr>
              <th>Pedido</th>
              <th>Finca</th>
              <th>Cantidad</th>
            </tr>
          </thead>
          <tbody>
            {lineasConPedido.map((d) => (
              <tr key={d.iddetalle}>
                <td className="mono">{d.idpedido}</td>
                <td>{nombreFinca(d.idcliente as string)}</td>
                <td className="mono">{d.cantidad}</td>
              </tr>
            ))}
            {lineasRelleno.map((d, index) => (
              <tr key={`relleno-${index}`}>
                <td className="text-secondary fst-italic" colSpan={2}>
                  Sobrante (sin pedido ni cliente)
                </td>
                <td className="mono">{d.cantidad}</td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : (
        <p className="text-secondary small mb-0">Esta producción no tiene líneas.</p>
      )}

      <div className="d-flex align-items-center justify-content-between">
        <span className="small fw-semibold">Total del lote</span>
        <span className="mono">{total}</span>
      </div>

      {produccion.calidades.length > 0 ? (
        <div className="d-flex flex-column gap-2">
          <span className="small fw-semibold">Análisis de calidad</span>
          <table className="table table-sm mb-0 app-table">
            <thead>
              <tr>
                <th>Tipo</th>
                <th>Registrado por</th>
                <th>Fecha</th>
                <th>Resultado</th>
              </tr>
            </thead>
            <tbody>
              {produccion.calidades.map((c) => (
                <tr key={c.idcalidad}>
                  <td>{c.tipoAnalisis.nombre}</td>
                  <td>{c.usuarioanalisis}</td>
                  <td className="mono">{new Date(c.fecharegistro).toLocaleString("es-CO")}</td>
                  <td>
                    {c.resultado === null ? (
                      <Badge tone="warning">Pendiente</Badge>
                    ) : c.resultado === "ACEPTADA" ? (
                      <Badge tone="success">Aceptada</Badge>
                    ) : (
                      <Badge tone="critical">Rechazada</Badge>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : null}

      {produccion.enviadoACalidad ? (
        <p className="text-secondary small mb-0">
          El registro y la evaluación del análisis se hacen desde la sección Calidad.
        </p>
      ) : null}
    </div>
  );
}

/** SIN_INICIAR -> EN_PROCESO: elige la fase de proceso (con eso se arma el
 * lote); la fecha y hora de inicio las pone el backend automáticamente. */
function IniciarProduccionModal({
  produccion,
  onClose,
  onCambio,
}: {
  produccion: ProduccionDTO;
  onClose: () => void;
  onCambio: () => void;
}) {
  const { notifySuccess, notifyError } = useToast();
  const [fases, setFases] = useState<EstadoProcesoProduccionDTO[]>([]);
  const [metodos, setMetodos] = useState<MetodoProduccionDTO[]>([]);
  const [idestadoprocesoproduccion, setIdestadoprocesoproduccion] = useState("");
  const [idmetodoproduccion, setIdmetodoproduccion] = useState("");
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    Promise.all([estadoProcesoProduccionApi.listar(), metodoProduccionApi.listar()])
      .then(([f, m]) => {
        setFases(f);
        setMetodos(m);
      })
      .catch((err) => notifyError(err, "No se pudieron cargar las fases de proceso o los métodos de producción"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function confirmar() {
    if (!idestadoprocesoproduccion || !idmetodoproduccion) return;
    setEnviando(true);
    try {
      const mensaje = await produccionApi.cambiarEstado(produccion.idop, "EN_PROCESO", { idestadoprocesoproduccion, idmetodoproduccion });
      notifySuccess(mensaje);
      onCambio();
      onClose();
    } catch (err) {
      notifyError(err, "No se pudo iniciar la producción");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal open title={`Iniciar producción ${produccion.idop}`} onClose={onClose}>
      <div className="d-flex flex-column gap-3">
        <p className="small text-secondary mb-0">La fecha y hora de inicio quedan registradas automáticamente al confirmar.</p>
        <SelectField
          label="Método de producción"
          required
          value={idmetodoproduccion}
          onChange={(e) => setIdmetodoproduccion(e.target.value)}
        >
          <option value="">Seleccione…</option>
          {metodos.map((m) => (
            <option key={m.idmetodoproduccion} value={m.idmetodoproduccion}>
              {m.nombre}
            </option>
          ))}
        </SelectField>
        <SelectField
          label="Fase de proceso"
          required
          value={idestadoprocesoproduccion}
          onChange={(e) => setIdestadoprocesoproduccion(e.target.value)}
        >
          <option value="">Seleccione…</option>
          {fases.map((f) => (
            <option key={f.id} value={f.id}>
              {f.convencion} — {f.significado}
            </option>
          ))}
        </SelectField>
        <Button onClick={confirmar} busy={enviando} disabled={!idestadoprocesoproduccion || !idmetodoproduccion}>
          Iniciar producción
        </Button>
      </div>
    </Modal>
  );
}

/** EN_PROCESO -> TERMINADA: pide la fecha de vencimiento del lote; la fecha
 * y hora de fin las pone el backend automáticamente. */
function FinalizarProduccionModal({
  produccion,
  onClose,
  onCambio,
}: {
  produccion: ProduccionDTO;
  onClose: () => void;
  onCambio: () => void;
}) {
  const { notifySuccess, notifyError } = useToast();
  const [fechavencimiento, setFechavencimiento] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function confirmar() {
    if (!fechavencimiento) return;
    setEnviando(true);
    try {
      const mensaje = await produccionApi.cambiarEstado(produccion.idop, "TERMINADA", { fechavencimiento });
      notifySuccess(mensaje);
      onCambio();
      onClose();
    } catch (err) {
      notifyError(err, "No se pudo finalizar la producción");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal open title={`Finalizar producción ${produccion.idop}`} onClose={onClose}>
      <div className="d-flex flex-column gap-3">
        <p className="small text-secondary mb-0">La fecha y hora de fin quedan registradas automáticamente al confirmar.</p>
        <TextField
          label="Fecha de vencimiento del lote"
          type="date"
          required
          value={fechavencimiento}
          onChange={(e) => setFechavencimiento(e.target.value)}
        />
        <Button onClick={confirmar} busy={enviando} disabled={!fechavencimiento}>
          Finalizar producción
        </Button>
      </div>
    </Modal>
  );
}

