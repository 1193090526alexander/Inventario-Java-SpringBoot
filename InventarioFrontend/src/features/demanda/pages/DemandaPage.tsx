import { useCallback, useEffect, useMemo, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { Modal } from "../../../core/ui/Modal";
import { Badge } from "../../../core/ui/Badge";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { Table } from "../../../core/ui/Table";
import type { Column } from "../../../core/ui/Table";
import { SelectField, TextField } from "../../../core/ui/Field";
import { useToast } from "../../../core/ui/ToastProvider";
import { EstadoBadge } from "../../pedidos/components/EstadoBadge";
import { IconLayers } from "../../../core/ui/icons";
import { clientesApi } from "../../clientes/api/clientesApi";
import { pedidosApi } from "../../pedidos/api/pedidosApi";
import { demandaApi, type ItemProduccionInput } from "../api/demandaApi";
import { profesionalApi } from "../api/profesionalApi";
import { configuracionEmpresaApi } from "../api/configuracionEmpresaApi";
import type { ClienteDTO, DemandaCepaDTO, DetallePedidoDTO, PedidoDTO, ProfesionalDTO } from "../../../core/api/types";

interface FilaDemanda {
  key: string;
  pedido: PedidoDTO;
  detalle: DetallePedidoDTO;
  demandaCepa: DemandaCepaDTO | undefined;
  pendiente: boolean;
}

// Una vez el pedido ya salió (o ya se entregó/canceló) no hay nada más que
// agendar en el kardex desde acá — se saca de la lista en vez de dejarlo
// como fila "Cubierta" muerta. Ver EstadoPedidoController y el seed de
// estadopedido para los nombres exactos.
const ESTADOS_PEDIDO_YA_RESUELTOS = new Set(["ENVIADO", "ENTREGADO", "CANCELADO"]);

function aplanar(pedidos: PedidoDTO[], demanda: DemandaCepaDTO[]): FilaDemanda[] {
  const filas: FilaDemanda[] = [];
  for (const pedido of pedidos) {
    if (pedido.estadoPedido && ESTADOS_PEDIDO_YA_RESUELTOS.has(pedido.estadoPedido.nombre)) continue;
    for (const detalle of pedido.detalles) {
      const demandaCepa = demanda.find((d) => d.cepa.idcepa === detalle.cepa.idcepa);
      const pendiente = Boolean(demandaCepa?.pendientes.some((p) => p.iddetalle === detalle.iddetalle));
      // Sin pendiente: la línea ya quedó reservada contra stock o ya se
      // agrupó en una producción — tampoco vuelve a aparecer aquí.
      if (!pendiente) continue;
      filas.push({ key: `${pedido.idpedido}-${detalle.iddetalle ?? detalle.cepa.idcepa}`, pedido, detalle, demandaCepa, pendiente });
    }
  }
  return filas;
}

export function DemandaPage() {
  const { notifyError } = useToast();

  const [pedidos, setPedidos] = useState<PedidoDTO[] | null>(null);
  const [demanda, setDemanda] = useState<DemandaCepaDTO[]>([]);
  const [clientes, setClientes] = useState<ClienteDTO[]>([]);
  const [cargando, setCargando] = useState(false);
  const [seleccionReserva, setSeleccionReserva] = useState<FilaDemanda | null>(null);
  const [seleccionadasProduccion, setSeleccionadasProduccion] = useState<Set<string>>(new Set());
  const [modalProduccionAbierto, setModalProduccionAbierto] = useState(false);

  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      const [todosPedidos, demandaActual, todosClientes] = await Promise.all([
        pedidosApi.listar(),
        demandaApi.consultar(),
        clientesApi.listar(),
      ]);
      setPedidos([...todosPedidos].reverse());
      setDemanda(demandaActual);
      setClientes(todosClientes);
    } catch (err) {
      notifyError(err, "No se pudo cargar la información de pedidos y demanda");
    } finally {
      setCargando(false);
    }
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const nombreFinca = useMemo(() => {
    const mapa = new Map(clientes.map((c) => [c.idcliente, c.finca]));
    return (idcliente: string | null) => (idcliente ? mapa.get(idcliente) ?? idcliente.slice(0, 8) : "Reserva interna");
  }, [clientes]);

  const filas = useMemo(() => (pedidos ? aplanar(pedidos, demanda) : []), [pedidos, demanda]);

  // Reabre el modal de reserva con datos frescos si estaba abierto cuando se recargó todo.
  useEffect(() => {
    if (!seleccionReserva) return;
    const actualizada = filas.find((f) => f.key === seleccionReserva.key);
    setSeleccionReserva(actualizada ?? null);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [filas]);

  // La producción solo puede ser de una cepa a la vez: la primera fila marcada
  // fija la cepa y bloquea el checkbox de cualquier otra cepa distinta.
  const cepaSeleccionada = useMemo(() => {
    const primeraKey = [...seleccionadasProduccion][0];
    return filas.find((f) => f.key === primeraKey)?.detalle.cepa.idcepa;
  }, [seleccionadasProduccion, filas]);

  function toggleSeleccionProduccion(key: string) {
    setSeleccionadasProduccion((prev) => {
      const next = new Set(prev);
      if (next.has(key)) next.delete(key);
      else next.add(key);
      return next;
    });
  }

  const filasSeleccionadasProduccion = filas.filter((f) => seleccionadasProduccion.has(f.key));

  const columnas: Column<FilaDemanda>[] = [
    {
      header: "",
      render: (f) =>
        f.pendiente ? (
          <input
            type="checkbox"
            className="form-check-input"
            checked={seleccionadasProduccion.has(f.key)}
            disabled={Boolean(cepaSeleccionada) && cepaSeleccionada !== f.detalle.cepa.idcepa}
            onChange={() => toggleSeleccionProduccion(f.key)}
            aria-label={`Seleccionar línea ${f.detalle.iddetalle ?? ""} para producción`}
          />
        ) : null,
    },
    { header: "Pedido", render: (f) => f.pedido.idpedido, mono: true },
    { header: "Finca", render: (f) => nombreFinca(f.pedido.idcliente) },
    { header: "Estado", render: (f) => <EstadoBadge nombre={f.pedido.estadoPedido?.nombre ?? ""} /> },
    { header: "Envío", render: (f) => new Date(f.pedido.fechaenvio).toLocaleDateString("es-CO") },
    {
      header: "Anticipado",
      render: (f) => (f.pedido.pedidoanticipado ? <Badge tone="gold">Sí</Badge> : <Badge tone="neutral">No</Badge>),
    },
    { header: "Cepa", render: (f) => f.detalle.cepa.idcepa, mono: true },
    { header: "Especie", render: (f) => <em className="fst-italic">{f.detalle.cepa.especie?.nombre}</em> },
    { header: "Cantidad", render: (f) => f.detalle.cantidad, mono: true },
    {
      header: "",
      render: (f) =>
        f.pedido.pedidoanticipado && f.pendiente ? (
          <button
            type="button"
            className="btn btn-sm btn-link text-body p-1"
            aria-label="Reservar en inventario"
            title="Reservar en inventario"
            onClick={() => setSeleccionReserva(f)}
          >
            <IconLayers size={17} />
          </button>
        ) : null,
    },
  ];

  return (
    <div>
      <PageHeader
        eyebrow="Pedidos"
        title="Demanda"
        subtitle="Líneas de pedido que todavía no tienen cobertura, una por cepa. Marca líneas para enviarlas a producción, o resérvalas contra stock ya disponible. Ya cubiertas, despachadas, entregadas o canceladas no vuelven a aparecer aquí."
      />

      <Card>
        <CardHeader
          title="Pedidos"
          subtitle={pedidos ? `${filas.length} línea(s)` : undefined}
          actions={
            seleccionadasProduccion.size > 0 ? (
              <Button onClick={() => setModalProduccionAbierto(true)}>Enviar a producción ({seleccionadasProduccion.size})</Button>
            ) : null
          }
        />
        {cargando ? (
          <LoadingScreen label="Cargando pedidos…" />
        ) : filas.length === 0 ? (
          <EmptyState title="No hay pedidos registrados" description="Todavía no se ha registrado ningún pedido." />
        ) : (
          <Table columns={columnas} rows={filas} rowKey={(f) => f.key} />
        )}
      </Card>

      {seleccionReserva ? (
        <ReservarModal fila={seleccionReserva} onClose={() => setSeleccionReserva(null)} onCambio={cargar} />
      ) : null}

      {modalProduccionAbierto ? (
        <EnviarProduccionModal
          filas={filasSeleccionadasProduccion}
          onClose={() => setModalProduccionAbierto(false)}
          onCambio={() => {
            setSeleccionadasProduccion(new Set());
            cargar();
          }}
        />
      ) : null}
    </div>
  );
}

/** Solo reserva stock ya disponible contra una línea puntual. Enviar a
 * producción es una acción independiente (ver EnviarProduccionModal): no
 * hace falta pasar por aquí ni tener nada reservado para poder producir. */
function ReservarModal({ fila, onClose, onCambio }: { fila: FilaDemanda; onClose: () => void; onCambio: () => void }) {
  const { notifySuccess, notifyError } = useToast();
  const { pedido, detalle, demandaCepa } = fila;
  const iddetalle = detalle.iddetalle as string;

  const [items, setItems] = useState<{ idkardex: string; lote: string; cantidad: number }[]>([]);
  const [kardexElegido, setKardexElegido] = useState("");
  const [cantidadReserva, setCantidadReserva] = useState(1);
  const [guardando, setGuardando] = useState(false);

  const disponible = useMemo(() => demandaCepa?.disponible ?? [], [demandaCepa]);
  const cantidadReservadaAcumulada = items.reduce((acc, i) => acc + i.cantidad, 0);
  const cantidadRestante = detalle.cantidad - cantidadReservadaAcumulada;

  const disponibleRestante = useMemo(() => {
    const usado = new Map<string, number>();
    for (const item of items) usado.set(item.idkardex, (usado.get(item.idkardex) ?? 0) + item.cantidad);
    return new Map(disponible.map((k) => [k.idkardex, k.cantidad - (usado.get(k.idkardex) ?? 0)]));
  }, [disponible, items]);

  const kardexOpciones = disponible.filter((k) => (disponibleRestante.get(k.idkardex) ?? 0) > 0);

  function agregarItem() {
    if (!kardexElegido || cantidadReserva <= 0) return;
    const maxDisponible = disponibleRestante.get(kardexElegido) ?? 0;
    if (cantidadReserva > maxDisponible || cantidadReserva > cantidadRestante) return;
    const kardex = disponible.find((k) => k.idkardex === kardexElegido);
    if (!kardex) return;
    setItems((prev) => [...prev, { idkardex: kardexElegido, lote: kardex.lote, cantidad: cantidadReserva }]);
    setCantidadReserva(1);
    setKardexElegido("");
  }

  function quitarItem(index: number) {
    setItems((prev) => prev.filter((_, i) => i !== index));
  }

  async function confirmarReserva() {
    if (items.length === 0) return;
    setGuardando(true);
    try {
      const mensaje = await demandaApi.reservar(items.map((i) => ({ idkardex: i.idkardex, iddetalle, cantidad: i.cantidad })));
      notifySuccess(mensaje);
      setItems([]);
      onCambio();
      onClose();
    } catch (err) {
      notifyError(err, "No se pudo confirmar la reserva");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <Modal open title={`Pedido ${pedido.idpedido} — cepa ${detalle.cepa.idcepa}`} onClose={onClose}>
      <div className="d-flex flex-column gap-3">
        <p className="small text-secondary mb-0">
          Cantidad pedida: <strong>{detalle.cantidad}</strong>. Faltan por cubrir: <strong>{cantidadRestante}</strong>.
        </p>

        {kardexOpciones.length === 0 ? (
          <p className="text-secondary small">No hay stock disponible de esta cepa.</p>
        ) : (
          <>
            <div className="row g-2 align-items-end">
              <div className="col-12 col-md-6">
                <SelectField
                  label="Lote"
                  value={kardexElegido}
                  onChange={(e) => {
                    const idkardex = e.target.value;
                    setKardexElegido(idkardex);
                    // Al elegir el lote, la cantidad se autocompleta con lo
                    // máximo que tiene sentido: lo que falta por cubrir del
                    // pedido, topado por lo que ese lote realmente tiene
                    // disponible — el usuario ya no tiene que calcularlo ni
                    // escribirlo a mano, aunque puede ajustarlo si quiere
                    // repartir entre varios lotes.
                    const disponibleDelLote = disponibleRestante.get(idkardex) ?? 0;
                    setCantidadReserva(idkardex ? Math.max(1, Math.min(disponibleDelLote, cantidadRestante)) : 1);
                  }}
                >
                  <option value="">Seleccione…</option>
                  {kardexOpciones.map((k) => (
                    <option key={k.idkardex} value={k.idkardex}>
                      {k.lote} (disp. {disponibleRestante.get(k.idkardex)})
                    </option>
                  ))}
                </SelectField>
              </div>
              <div className="col-8 col-md-3">
                <TextField
                  label="Cantidad"
                  type="number"
                  min={1}
                  max={cantidadRestante}
                  value={cantidadReserva}
                  onChange={(e) => setCantidadReserva(Number(e.target.value))}
                />
              </div>
              <div className="col-4 col-md-3">
                <Button variant="secondary" onClick={agregarItem} disabled={!kardexElegido || cantidadRestante <= 0}>
                  Agregar
                </Button>
              </div>
            </div>

            {items.length > 0 ? (
              <ul className="list-unstyled mb-0 d-flex flex-column gap-1">
                {items.map((item, index) => (
                  <li key={index} className="d-flex align-items-center justify-content-between small border-bottom pb-1">
                    <span>
                      Lote <span className="mono">{item.lote}</span>: {item.cantidad}
                    </span>
                    <Button variant="ghost" onClick={() => quitarItem(index)}>
                      Quitar
                    </Button>
                  </li>
                ))}
              </ul>
            ) : null}

            <div>
              <Button onClick={confirmarReserva} busy={guardando} disabled={items.length === 0}>
                Confirmar reserva {items.length > 0 ? `(${cantidadReservadaAcumulada})` : ""}
              </Button>
            </div>
          </>
        )}
      </div>
    </Modal>
  );
}

/** Agrupa las líneas seleccionadas en la tabla en una producción nueva,
 * completando con cantidad de relleno (sin cliente ni número de pedido) lo
 * que falte para llegar al tamaño de lote si la selección no alcanza. No
 * depende de que nada esté reservado en el inventario. */
function EnviarProduccionModal({
  filas,
  onClose,
  onCambio,
}: {
  filas: FilaDemanda[];
  onClose: () => void;
  onCambio: () => void;
}) {
  const { notifySuccess, notifyError } = useToast();
  const idcepa = filas[0]?.detalle.cepa.idcepa ?? "";

  const [idprofesional, setIdprofesional] = useState("");
  const [profesionales, setProfesionales] = useState<ProfesionalDTO[]>([]);
  const [litrosPorLote, setLitrosPorLote] = useState<number | null>(null);
  const [guardando, setGuardando] = useState(false);

  useEffect(() => {
    profesionalApi.listar().then(setProfesionales).catch((err) => notifyError(err, "No se pudieron cargar los profesionales"));
    configuracionEmpresaApi
      .consultar()
      .then((c) => setLitrosPorLote(c.litrosporlote))
      .catch((err) => notifyError(err, "No se pudo cargar la configuración de litros por lote"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const totalSeleccionado = filas.reduce((acc, f) => acc + f.detalle.cantidad, 0);
  // La cantidad de relleno no se digita: siempre es lo que falte para
  // completar el tamaño de lote, calculado a partir de lo seleccionado.
  const cantidadFaltante = litrosPorLote ? Math.max(0, litrosPorLote - totalSeleccionado) : 0;
  const total = totalSeleccionado + cantidadFaltante;

  async function confirmar() {
    if (!litrosPorLote || total === 0 || total > litrosPorLote || !idprofesional) return;
    setGuardando(true);
    try {
      const items: ItemProduccionInput[] = filas.map((f) => ({ iddetalle: f.detalle.iddetalle as string, cantidad: f.detalle.cantidad }));
      if (cantidadFaltante > 0) {
        items.push({ iddetalle: null, cantidad: cantidadFaltante });
      }
      const mensaje = await demandaApi.crearProduccion({ idcepa, items, idprofesional });
      notifySuccess(mensaje);
      onCambio();
      onClose();
    } catch (err) {
      notifyError(err, "No se pudo crear la producción");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <Modal open title={`Enviar a producción — cepa ${idcepa}`} onClose={onClose}>
      <div className="d-flex flex-column gap-3">
        <p className="small text-secondary mb-0">
          El método de producción se asigna después, al iniciar la producción desde la pantalla de Producción.
        </p>

        <ul className="list-unstyled mb-0 d-flex flex-column gap-1">
          {filas.map((f) => (
            <li key={f.key} className="small d-flex justify-content-between border-bottom pb-1">
              <span>
                Pedido <span className="mono">{f.pedido.idpedido}</span>
              </span>
              <span className="mono">{f.detalle.cantidad}</span>
            </li>
          ))}
          {cantidadFaltante > 0 ? (
            <li className="small d-flex justify-content-between border-bottom pb-1">
              <span className="text-secondary fst-italic">Sobrante (sin pedido ni cliente)</span>
              <span className="mono">{cantidadFaltante}</span>
            </li>
          ) : null}
        </ul>

        <div className="row g-2 align-items-end">
          <div className="col-12">
            <SelectField label="Profesional" value={idprofesional} onChange={(e) => setIdprofesional(e.target.value)}>
              <option value="">Seleccione…</option>
              {profesionales.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nombreCompleto || p.correo}
                </option>
              ))}
            </SelectField>
          </div>
        </div>

        <p className={`small mb-0 ${!litrosPorLote || total > litrosPorLote || total === 0 ? "text-danger" : "text-secondary"}`}>
          {litrosPorLote ? (
            <>
              Total del lote: {total} / {litrosPorLote}
            </>
          ) : (
            "Esta empresa todavía no tiene configurado el máximo de litros por lote (Empresa → Configuración)"
          )}
        </p>

        <div>
          <Button onClick={confirmar} busy={guardando} disabled={!litrosPorLote || total === 0 || total > litrosPorLote || !idprofesional}>
            Crear producción
          </Button>
        </div>
      </div>
    </Modal>
  );
}
