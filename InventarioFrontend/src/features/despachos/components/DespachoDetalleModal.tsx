import { useCallback, useEffect, useState } from "react";
import { Modal } from "../../../core/ui/Modal";
import { Button } from "../../../core/ui/Button";
import { SelectField, TextField } from "../../../core/ui/Field";
import { Checkbox } from "../../../core/ui/Checkbox";
import { Badge } from "../../../core/ui/Badge";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { EmptyState } from "../../../core/ui/EmptyState";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { despachosApi } from "../api/despachosApi";
import { transportadorasApi } from "../../transportadoras/api/transportadorasApi";
import { EstadoDespachoBadge } from "./EstadoDespachoBadge";
import type { DespachoDTO, DetalleDespachoDTO, DetalleDespachoLoteDTO, EmpresaTransportadoraDTO, PedidoDTO, SedeTransportadoraDTO } from "../../../core/api/types";

interface Props {
  idespacho: string | null;
  onClose: () => void;
  /** Se dispara cada vez que algo del despacho cambia, para que la lista de
   * atrás (DespachosPage) se refresque también. */
  onCambio: () => void;
}

export function DespachoDetalleModal({ idespacho, onClose, onCambio }: Props) {
  const { notifySuccess, notifyError } = useToast();
  const { username } = useAuth();

  const [despacho, setDespacho] = useState<DespachoDTO | null>(null);

  const cargar = useCallback(() => {
    if (!idespacho) return;
    despachosApi.consultar(idespacho).then(setDespacho).catch((err) => notifyError(err, "No se pudo cargar el despacho"));
  }, [idespacho, notifyError]);

  useEffect(() => {
    setDespacho(null);
    cargar();
  }, [idespacho, cargar]);

  function refrescar(mensaje: string) {
    notifySuccess(mensaje);
    cargar();
    onCambio();
  }

  if (!idespacho) return null;

  return (
    <Modal open={idespacho !== null} title={`Despacho ${idespacho}`} onClose={onClose} size="xl">
      {!despacho ? (
        <LoadingScreen label="Cargando despacho…" />
      ) : (
        <div className="d-flex flex-column gap-4">
          <div className="d-flex justify-content-between align-items-start flex-wrap gap-2">
            <div>
              <EstadoDespachoBadge estado={despacho.estado} />
              <p className="text-muted small mb-0 mt-2">
                Responsable: <strong>{despacho.idresponsable}</strong>
                {despacho.idvalidador ? (
                  <>
                    {" "}
                    · Validador: <strong>{despacho.idvalidador}</strong>
                  </>
                ) : null}
              </p>
              {despacho.direccion ? (
                <p className="text-muted small mb-0">
                  {despacho.direccion}
                  {despacho.municipio ? `, ${despacho.municipio}` : ""}
                </p>
              ) : (
                <p className="text-muted small mb-0 fst-italic">Sin dirección todavía — se toma del pedido al agregarlo</p>
              )}
            </div>
            <div className="text-end small text-muted">
              <div>Fecha estimada: {new Date(despacho.fechaestimada).toLocaleDateString()}</div>
              {despacho.fechareal ? <div>Fecha real: {new Date(despacho.fechareal).toLocaleDateString()}</div> : null}
              {despacho.guiaenvio ? <div>Guía: {despacho.guiaenvio}</div> : null}
            </div>
          </div>

          {despacho.estado === "BORRADOR" ? <SeccionAgregarPedido idespacho={idespacho} onListo={refrescar} /> : null}

          {despacho.estado !== "BORRADOR" && despacho.detalles.length > 0 ? (
            <SeccionDetalles despacho={despacho} soloLectura={despacho.estado !== "EN_PREPARACION"} onListo={refrescar} />
          ) : null}

          {despacho.estado === "EN_VALIDACION" ? (
            <SeccionValidar idespacho={idespacho} responsable={despacho.idresponsable} usuarioActual={username} onListo={refrescar} />
          ) : null}

          {despacho.estado === "LISTO_PARA_ENVIAR" ? <SeccionTransporte idespacho={idespacho} onListo={refrescar} /> : null}

          {despacho.estado === "DESPACHADO" ? <SeccionEntrega despacho={despacho} /> : null}

          {despacho.estado === "BORRADOR" || despacho.estado === "EN_PREPARACION" || despacho.estado === "EN_VALIDACION" ? (
            <SeccionCancelar idespacho={idespacho} onListo={refrescar} onClose={onClose} />
          ) : null}
        </div>
      )}
    </Modal>
  );
}

function SeccionAgregarPedido({ idespacho, onListo }: { idespacho: string; onListo: (mensaje: string) => void }) {
  const { notifyError } = useToast();
  const [pedidos, setPedidos] = useState<PedidoDTO[] | null>(null);
  const [idpedido, setIdpedido] = useState("");
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    despachosApi
      .pedidosDespachables()
      .then(setPedidos)
      .catch((err) => {
        notifyError(err, "No se pudieron cargar los pedidos disponibles");
        setPedidos([]);
      });
  }, [notifyError]);

  async function handleAsignar() {
    if (!idpedido) return;
    setEnviando(true);
    try {
      const mensaje = await despachosApi.asignarPedido(idespacho, idpedido);
      onListo(mensaje);
    } catch (err) {
      notifyError(err, "No se pudo agregar el pedido");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="border rounded-3 p-3 d-flex flex-column gap-3">
      <p className="fw-semibold mb-0">Agregar pedido</p>
      {pedidos === null ? (
        <LoadingScreen label="Buscando pedidos 100% disponibles en Kardex…" />
      ) : pedidos.length === 0 ? (
        <EmptyState title="Ningún pedido está 100% disponible en Kardex todavía" description="Solo aparecen aquí pedidos completamente cubiertos y sin otro despacho activo." />
      ) : (
        <div className="d-flex gap-2 align-items-end flex-wrap">
          <div style={{ minWidth: 280 }}>
            <SelectField label="Pedido" value={idpedido} onChange={(e) => setIdpedido(e.target.value)}>
              <option value="">Selecciona…</option>
              {pedidos.map((p) => (
                <option key={p.idpedido} value={p.idpedido}>
                  {p.idpedido} — {p.detalles.length} línea(s)
                </option>
              ))}
            </SelectField>
          </div>
          <Button type="button" busy={enviando} disabled={!idpedido} onClick={handleAsignar}>
            Agregar al despacho
          </Button>
        </div>
      )}
    </div>
  );
}

function SeccionDetalles({
  despacho,
  soloLectura,
  onListo,
}: {
  despacho: DespachoDTO;
  soloLectura: boolean;
  onListo: (mensaje: string) => void;
}) {
  return (
    <div className="d-flex flex-column gap-3">
      <p className="fw-semibold mb-0">Productos del despacho</p>
      {despacho.detalles.map((detalle) => (
        <DetalleCard key={detalle.iddetalledespacho} idespacho={despacho.idespacho} detalle={detalle} soloLectura={soloLectura} onListo={onListo} />
      ))}
    </div>
  );
}

const ESTADO_DETALLE_TONE: Record<string, "warning" | "accent" | "success" | "neutral"> = {
  PENDIENTE: "neutral",
  EMPACANDO: "warning",
  EMPACADO: "accent",
  VALIDADO: "success",
  DESPACHADO: "success",
};

function DetalleCard({
  idespacho,
  detalle,
  soloLectura,
  onListo,
}: {
  idespacho: string;
  detalle: DetalleDespachoDTO;
  soloLectura: boolean;
  onListo: (mensaje: string) => void;
}) {
  const { notifyError } = useToast();
  const [lotesDisponibles, setLotesDisponibles] = useState<DetalleDespachoLoteDTO[] | null>(null);
  const [idkardex, setIdkardex] = useState("");
  const [cantidad, setCantidad] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [marcando, setMarcando] = useState(false);

  const puedeAsignarLote = !soloLectura && detalle.cantidadpendiente > 0;

  useEffect(() => {
    if (!puedeAsignarLote) return;
    despachosApi
      .lotesDisponibles(detalle.iddetalledespacho)
      .then(setLotesDisponibles)
      .catch(() => setLotesDisponibles([]));
  }, [detalle.iddetalledespacho, puedeAsignarLote, detalle.cantidadpendiente]);

  async function handleAsignarLote() {
    const cantidadNum = Number(cantidad);
    if (!idkardex || !cantidadNum || cantidadNum <= 0) return;
    setEnviando(true);
    try {
      const mensaje = await despachosApi.asignarLote(idespacho, {
        iddetalledespacho: detalle.iddetalledespacho,
        idkardex,
        cantidadasignada: cantidadNum,
      });
      setIdkardex("");
      setCantidad("");
      onListo(mensaje);
    } catch (err) {
      notifyError(err, "No se pudo asignar el lote");
    } finally {
      setEnviando(false);
    }
  }

  async function handleMarcarEmpacado(empacado: boolean) {
    setMarcando(true);
    try {
      const mensaje = await despachosApi.marcarEmpacado(detalle.iddetalledespacho, empacado);
      onListo(mensaje);
    } catch (err) {
      notifyError(err, "No se pudo actualizar el empaque");
    } finally {
      setMarcando(false);
    }
  }

  return (
    <div className="border rounded-3 p-3 d-flex flex-column gap-2">
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-2">
        <div>
          <p className="fw-semibold mb-0">
            {detalle.idcepa}
            {detalle.especie ? <span className="text-muted fw-normal"> · {detalle.especie}</span> : null}
          </p>
          <p className="small text-muted mb-0">
            Solicitado: {detalle.cantidadsolicitada} · Pendiente: {detalle.cantidadpendiente} · Confirmado: {detalle.cantidadconfirmada}
          </p>
        </div>
        <Badge tone={ESTADO_DETALLE_TONE[detalle.estado] ?? "neutral"}>{detalle.estado.replace("_", " ")}</Badge>
      </div>

      {detalle.lotes.length > 0 ? (
        <ul className="small mb-0 ps-3">
          {detalle.lotes.map((lote) => (
            <li key={lote.iddetalledespacholote ?? lote.idkardex}>
              Lote {lote.lote}: {lote.cantidadasignada} unidades
            </li>
          ))}
        </ul>
      ) : null}

      {puedeAsignarLote ? (
        lotesDisponibles === null ? (
          <LoadingScreen label="Buscando lotes disponibles…" />
        ) : lotesDisponibles.length === 0 ? (
          <p className="small text-muted mb-0">No hay lotes reservados disponibles para asignar todavía.</p>
        ) : (
          <div className="d-flex gap-2 align-items-end flex-wrap">
            <div style={{ minWidth: 200 }}>
              <SelectField label="Lote" value={idkardex} onChange={(e) => setIdkardex(e.target.value)}>
                <option value="">Selecciona…</option>
                {lotesDisponibles.map((l) => (
                  <option key={l.idkardex} value={l.idkardex}>
                    {l.lote} (disponible: {l.cantidadasignada})
                  </option>
                ))}
              </SelectField>
            </div>
            <div style={{ width: 120 }}>
              <TextField label="Cantidad" type="number" min={1} value={cantidad} onChange={(e) => setCantidad(e.target.value)} />
            </div>
            <Button type="button" variant="secondary" busy={enviando} disabled={!idkardex || !cantidad} onClick={handleAsignarLote}>
              Asignar lote
            </Button>
          </div>
        )
      ) : null}

      {!soloLectura ? (
        <Checkbox
          label="Producto empacado"
          checked={detalle.estado === "EMPACADO"}
          disabled={marcando || (detalle.cantidadpendiente > 0 && detalle.estado !== "EMPACADO")}
          onChange={(e) => handleMarcarEmpacado(e.target.checked)}
        />
      ) : null}
    </div>
  );
}

export function SeccionValidar({
  idespacho,
  responsable,
  usuarioActual,
  onListo,
}: {
  idespacho: string;
  responsable: string;
  usuarioActual: string | null;
  onListo: (mensaje: string) => void;
}) {
  const { notifyError } = useToast();
  const [observaciones, setObservaciones] = useState("");
  const [enviando, setEnviando] = useState(false);
  const esElMismoResponsable = !!usuarioActual && usuarioActual.toLowerCase() === responsable.toLowerCase();

  async function handleValidar(aprobado: boolean) {
    setEnviando(true);
    try {
      const mensaje = await despachosApi.validar(idespacho, { aprobado, observaciones: observaciones || undefined });
      setObservaciones("");
      onListo(mensaje);
    } catch (err) {
      notifyError(err, "No se pudo registrar la validación");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="border rounded-3 p-3 d-flex flex-column gap-3">
      <p className="fw-semibold mb-0">Validación</p>
      {esElMismoResponsable ? (
        <p className="small text-danger mb-0">Quien preparó este despacho no puede validarlo — necesita entrar otra persona.</p>
      ) : null}
      <TextField
        label="Observaciones (obligatorio si vas a devolver a preparación)"
        value={observaciones}
        onChange={(e) => setObservaciones(e.target.value)}
      />
      <div className="d-flex gap-2">
        <Button type="button" busy={enviando} disabled={esElMismoResponsable} onClick={() => handleValidar(true)}>
          Aprobar
        </Button>
        <Button type="button" variant="secondary" busy={enviando} disabled={esElMismoResponsable} onClick={() => handleValidar(false)}>
          Devolver a preparación
        </Button>
      </div>
    </div>
  );
}

export function SeccionTransporte({ idespacho, onListo }: { idespacho: string; onListo: (mensaje: string) => void }) {
  const { notifyError } = useToast();
  const [transportadoras, setTransportadoras] = useState<EmpresaTransportadoraDTO[]>([]);
  const [idempresatransportadora, setIdempresatransportadora] = useState("");
  const [sedes, setSedes] = useState<SedeTransportadoraDTO[]>([]);
  const [idsedetransportadora, setIdsedetransportadora] = useState("");
  const [domiciliarionombre, setDomiciliarionombre] = useState("");
  const [guiaenvio, setGuiaenvio] = useState("");
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    transportadorasApi.listar().then(setTransportadoras).catch(() => setTransportadoras([]));
  }, []);

  useEffect(() => {
    setIdsedetransportadora("");
    if (!idempresatransportadora) {
      setSedes([]);
      return;
    }
    transportadorasApi
      .listarSedes(idempresatransportadora)
      .then(setSedes)
      .catch(() => setSedes([]));
  }, [idempresatransportadora]);

  const completo = idempresatransportadora && idsedetransportadora && guiaenvio.trim();

  async function handleConfirmar() {
    if (!completo) return;
    setEnviando(true);
    try {
      const mensaje = await despachosApi.asignarTransporte(idespacho, {
        idempresatransportadora,
        idsedetransportadora,
        domiciliarionombre: domiciliarionombre || undefined,
        guiaenvio,
      });
      onListo(mensaje);
    } catch (err) {
      notifyError(err, "No se pudo asignar el transporte");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="border rounded-3 p-3 d-flex flex-column gap-3">
      <p className="fw-semibold mb-0">Asignar transporte y despachar</p>
      {transportadoras.length === 0 ? (
        <EmptyState title="No hay transportadoras registradas" description="Ve a Despachos → Transportadoras para registrar la primera." />
      ) : (
        <>
          <div className="row g-3">
            <div className="col-6">
              <SelectField label="Empresa transportadora" required value={idempresatransportadora} onChange={(e) => setIdempresatransportadora(e.target.value)}>
                <option value="">Selecciona…</option>
                {transportadoras.map((t) => (
                  <option key={t.idempresatransportadora} value={t.idempresatransportadora}>
                    {t.nombre}
                  </option>
                ))}
              </SelectField>
            </div>
            <div className="col-6">
              <SelectField label="Sede" required value={idsedetransportadora} onChange={(e) => setIdsedetransportadora(e.target.value)} disabled={!idempresatransportadora}>
                <option value="">Selecciona…</option>
                {sedes.map((s) => (
                  <option key={s.idsedetransportadora} value={s.idsedetransportadora}>
                    {s.nombresede} ({s.municipio.nombre})
                  </option>
                ))}
              </SelectField>
            </div>
          </div>
          <TextField label="Conductor / domiciliario" value={domiciliarionombre} onChange={(e) => setDomiciliarionombre(e.target.value)} />
          <TextField label="Guía de envío" required value={guiaenvio} onChange={(e) => setGuiaenvio(e.target.value)} />
          <Button type="button" busy={enviando} disabled={!completo} onClick={handleConfirmar}>
            Despachar
          </Button>
        </>
      )}
    </div>
  );
}

/** Solo informativa: quien confirma que el pedido llegó es el cliente, desde
 * un ícono en su propio pedido (ver PedidosPage → AccionRecibidoCelda) — acá
 * no hay ningún botón que lo pueda hacer por él. */
function SeccionEntrega({ despacho }: { despacho: DespachoDTO }) {
  return (
    <div className="border rounded-3 p-3 d-flex flex-column gap-2">
      <p className="fw-semibold mb-0">En camino</p>
      <p className="small text-muted mb-0">
        {despacho.nombreEmpresaTransportadora} — {despacho.nombreSedeTransportadora} · Guía {despacho.guiaenvio}
        {despacho.domiciliarionombre ? ` · ${despacho.domiciliarionombre}` : ""}
      </p>
      <p className="small text-secondary fst-italic mb-0">Esperando a que el cliente confirme la recepción desde su pedido.</p>
    </div>
  );
}

function SeccionCancelar({ idespacho, onListo, onClose }: { idespacho: string; onListo: (mensaje: string) => void; onClose: () => void }) {
  const { notifyError } = useToast();
  const [enviando, setEnviando] = useState(false);

  async function handleCancelar() {
    if (!window.confirm("¿Cancelar este despacho? Esta acción no se puede deshacer.")) return;
    setEnviando(true);
    try {
      const mensaje = await despachosApi.cancelar(idespacho);
      onListo(mensaje);
      onClose();
    } catch (err) {
      notifyError(err, "No se pudo cancelar el despacho");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="d-flex justify-content-end">
      <Button type="button" variant="secondary" busy={enviando} onClick={handleCancelar}>
        Cancelar despacho
      </Button>
    </div>
  );
}
