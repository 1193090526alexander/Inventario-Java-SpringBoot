import { useCallback, useEffect, useMemo, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { Badge } from "../../../core/ui/Badge";
import { Table, type Column } from "../../../core/ui/Table";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { RowActionsMenu, type RowActionItem } from "../../../core/ui/RowActionsMenu";
import { IconCheckCircle } from "../../../core/ui/icons";
import { useAuth } from "../../../core/auth/AuthContext";
import { ClienteSelect } from "../../clientes/components/ClienteSelect";
import { EspecieSelect } from "../../especies/components/EspecieSelect";
import { clientesApi } from "../../clientes/api/clientesApi";
import { pedidosApi, type FiltroPedido } from "../api/pedidosApi";
import { estadoPedidoApi } from "../../estadopedido/api/estadoPedidoApi";
import { EstadoBadge } from "../components/EstadoBadge";
import { EstadoAvance } from "../components/EstadoAvance";
import type { ClienteDTO, DetallePedidoDTO, EstadoPedidoDTO, PedidoDTO } from "../../../core/api/types";

const FILTROS_VACIOS: FiltroPedido = { idcliente: "", idpedido: "", idcepa: "", idespecie: "" };

interface FilaPedido {
  key: string;
  pedido: PedidoDTO;
  detalle: DetallePedidoDTO;
}

/** Aplana pedidos+detalles en filas; cuando hay filtro de cepa/especie solo deja
 * el detalle que realmente coincide, no todos los detalles del pedido. */
function aplanar(pedidos: PedidoDTO[], filtros: FiltroPedido): FilaPedido[] {
  const filas: FilaPedido[] = [];
  for (const pedido of pedidos) {
    for (const detalle of pedido.detalles) {
      if (filtros.idcepa && detalle.cepa.idcepa.toLowerCase() !== filtros.idcepa.trim().toLowerCase()) continue;
      if (filtros.idespecie && detalle.cepa.especie?.idespecie !== filtros.idespecie) continue;
      filas.push({ key: `${pedido.idpedido}-${detalle.iddetalle ?? detalle.cepa.idcepa}`, pedido, detalle });
    }
  }
  return filas;
}

function AccionEstadoCelda({
  pedido,
  estados,
  onCambiarEstado,
}: {
  pedido: PedidoDTO;
  estados: EstadoPedidoDTO[];
  onCambiarEstado: (idpedido: string, nombreEstado: string) => Promise<void>;
}) {
  const [enviando, setEnviando] = useState(false);

  // ENVIADO lo define Despachos al asignar transporte, y ENTREGADO lo
  // confirma el cliente desde su propio pedido — ninguno de los dos se
  // puede saltar a mano desde acá (ver PedidoValidator.validarCambioEstado,
  // que además lo bloquea en el backend).
  const opciones = estados.filter(
    (e) => e.nombre !== pedido.estadoPedido?.nombre && e.nombre !== "ENVIADO" && e.nombre !== "ENTREGADO",
  );
  if (opciones.length === 0) return null;

  async function elegir(nombreEstado: string) {
    setEnviando(true);
    try {
      await onCambiarEstado(pedido.idpedido, nombreEstado);
    } finally {
      setEnviando(false);
    }
  }

  const items: RowActionItem[] = opciones.map((e) => ({
    key: e.idestadopedido,
    label: e.nombre,
    onClick: () => elegir(e.nombre),
  }));

  return <RowActionsMenu items={items} busy={enviando} ariaLabel="Cambiar estado del pedido" />;
}

/** Solo el cliente ve esto, y solo mientras el pedido va en camino — una vez
 * despachado (estado ENVIADO), es el propio cliente quien confirma que ya
 * lo recibió; el empleado no lo hace por él. Ícono directo en la fila (sin
 * menú desplegable ni modal) para que sea un solo clic. */
function AccionRecibidoCelda({
  pedido,
  onConfirmar,
}: {
  pedido: PedidoDTO;
  onConfirmar: (idpedido: string) => Promise<void>;
}) {
  const [enviando, setEnviando] = useState(false);

  if (pedido.estadoPedido?.nombre !== "ENVIADO") return null;

  async function handleClick() {
    setEnviando(true);
    try {
      await onConfirmar(pedido.idpedido);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <button
      type="button"
      className="btn btn-sm btn-link text-body p-1"
      aria-label="Aceptar recibido"
      title="Aceptar recibido"
      disabled={enviando}
      onClick={handleClick}
    >
      {enviando ? <span className="spinner-border spinner-border-sm" aria-hidden="true" /> : <IconCheckCircle size={17} />}
    </button>
  );
}

export function PedidosPage() {
  const { hasRole } = useAuth();
  const { notifySuccess, notifyError } = useToast();
  const esCliente = hasRole("CLIENTE");

  const [pedidos, setPedidos] = useState<PedidoDTO[] | null>(null);
  const [cargando, setCargando] = useState(true);
  const [estados, setEstados] = useState<EstadoPedidoDTO[]>([]);
  const [clientes, setClientes] = useState<ClienteDTO[]>([]);
  const [filtros, setFiltros] = useState<FiltroPedido>(FILTROS_VACIOS);
  const [filtrosAplicados, setFiltrosAplicados] = useState<FiltroPedido>(FILTROS_VACIOS);

  useEffect(() => {
    // Solo ADMIN cambia el estado de un pedido; CLIENTE no necesita el catalogo de estados.
    if (esCliente) return;
    estadoPedidoApi.listar().then(setEstados).catch(() => undefined);
    clientesApi.listar().then(setClientes).catch(() => undefined);
  }, [esCliente]);

  const buscar = useCallback(
    (filtro: FiltroPedido) => {
      setCargando(true);
      pedidosApi
        .listar(filtro)
        .then((data) => setPedidos([...data].reverse()))
        .catch((err) => notifyError(err, "No se pudieron cargar los pedidos"))
        .finally(() => setCargando(false));
    },
    [notifyError],
  );

  // Carga inicial sin filtros: ADMIN/USUARIO ven todos, CLIENTE ve los suyos.
  useEffect(() => {
    buscar(FILTROS_VACIOS);
    setFiltrosAplicados(FILTROS_VACIOS);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  function handleBuscar(e: React.FormEvent) {
    e.preventDefault();
    setFiltrosAplicados(filtros);
    buscar(filtros);
  }

  function handleLimpiar() {
    setFiltros(FILTROS_VACIOS);
    setFiltrosAplicados(FILTROS_VACIOS);
    buscar(FILTROS_VACIOS);
  }

  async function handleCambiarEstado(idpedido: string, nombreEstado: string) {
    try {
      const mensaje = await pedidosApi.cambiarEstado(idpedido, nombreEstado);
      notifySuccess(mensaje);
      buscar(filtrosAplicados);
    } catch (err) {
      notifyError(err, "No se pudo cambiar el estado del pedido");
    }
  }

  async function handleConfirmarRecibido(idpedido: string) {
    try {
      const mensaje = await pedidosApi.confirmarRecibido(idpedido);
      notifySuccess(mensaje);
      buscar(filtrosAplicados);
    } catch (err) {
      notifyError(err, "No se pudo confirmar la recepción del pedido");
    }
  }

  const nombreFinca = useMemo(() => {
    const mapa = new Map(clientes.map((c) => [c.idcliente, c.finca]));
    return (idcliente: string | null) => (idcliente ? mapa.get(idcliente) ?? idcliente.slice(0, 8) : "Reserva interna");
  }, [clientes]);

  const filas = useMemo(() => (pedidos ? aplanar(pedidos, filtrosAplicados) : []), [pedidos, filtrosAplicados]);

  const columnas: Column<FilaPedido>[] = [
    { header: "Pedido", render: (f) => f.pedido.idpedido, mono: true },
    ...(esCliente ? [] : [{ header: "Finca", render: (f: FilaPedido) => nombreFinca(f.pedido.idcliente) }]),
    { header: "Estado pedido", render: (f) => <EstadoBadge nombre={f.pedido.estadoPedido?.nombre ?? ""} /> },
    { header: "Solicitado", render: (f) => new Date(f.pedido.fechasolicitud).toLocaleDateString("es-CO") },
    { header: "Envío", render: (f) => new Date(f.pedido.fechaenvio).toLocaleDateString("es-CO") },
    { header: "Sede", render: (f) => f.pedido.sede?.nombresede },
    {
      header: "Anticipado",
      render: (f) => (f.pedido.pedidoanticipado ? <Badge tone="gold">Sí</Badge> : <Badge tone="neutral">No</Badge>),
    },
    {
      header: "Envíos parciales",
      render: (f) => (f.pedido.enviosparciales ? <Badge tone="neutral">Sí</Badge> : <Badge tone="neutral">No</Badge>),
    },
    { header: "Cepa", render: (f) => f.detalle.cepa.idcepa, mono: true },
    { header: "Especie", render: (f) => <em className="fst-italic">{f.detalle.cepa.especie?.nombre}</em> },
    { header: "Cantidad", render: (f) => f.detalle.cantidad, mono: true },
    {
      header: "Avance de la línea",
      render: (f) => (f.detalle.estadoDetallePedido ? <EstadoAvance nombre={f.detalle.estadoDetallePedido.nombre} /> : "—"),
    },
    ...(esCliente
      ? [
          {
            header: "",
            width: "48px",
            render: (f: FilaPedido) => <AccionRecibidoCelda pedido={f.pedido} onConfirmar={handleConfirmarRecibido} />,
          },
        ]
      : [
          {
            header: "",
            width: "48px",
            render: (f: FilaPedido) => <AccionEstadoCelda pedido={f.pedido} estados={estados} onCambiarEstado={handleCambiarEstado} />,
          },
        ]),
  ];

  return (
    <div>
      <PageHeader
        eyebrow="Pedidos"
        title="Pedidos"
        subtitle={
          esCliente
            ? "Los pedidos de tu finca, uno por fila de cepa."
            : "Todos los pedidos y sus cepas, uno por fila. Filtra por número, cepa, especie o cliente."
        }
      />

      <Card>
        <CardHeader title="Filtros" />
        <form onSubmit={handleBuscar} className="row g-3 align-items-end">
          <div className="col-12 col-sm-6 col-lg-3">
            <TextField
              label="Número de pedido"
              placeholder="P26-0001"
              value={filtros.idpedido}
              onChange={(e) => setFiltros((f) => ({ ...f, idpedido: e.target.value }))}
            />
          </div>
          <div className="col-12 col-sm-6 col-lg-3">
            <TextField
              label="Cepa"
              placeholder="IH01"
              value={filtros.idcepa}
              onChange={(e) => setFiltros((f) => ({ ...f, idcepa: e.target.value }))}
            />
          </div>
          {esCliente ? null : (
            <div className="col-12 col-sm-6 col-lg-3">
              <EspecieSelect
                required={false}
                value={filtros.idespecie ?? ""}
                onChange={(idespecie) => setFiltros((f) => ({ ...f, idespecie }))}
              />
            </div>
          )}
          {esCliente ? null : (
            <div className="col-12 col-sm-6 col-lg-3">
              <ClienteSelect
                required={false}
                value={filtros.idcliente ?? ""}
                onChange={(idcliente) => setFiltros((f) => ({ ...f, idcliente }))}
              />
            </div>
          )}
          <div className="col-12 col-lg-3 d-flex gap-2">
            <Button type="submit">Buscar</Button>
            <Button type="button" variant="ghost" onClick={handleLimpiar}>
              Limpiar
            </Button>
          </div>
        </form>
      </Card>

      <Card className="mt-4">
        <CardHeader title="Resultados" subtitle={`${filas.length} fila${filas.length === 1 ? "" : "s"}`} />
        {cargando ? (
          <LoadingScreen label="Cargando pedidos…" />
        ) : filas.length === 0 ? (
          <EmptyState title="No se encontraron pedidos" description="Prueba ajustando o limpiando los filtros." />
        ) : (
          <Table columns={columnas} rows={filas} rowKey={(f) => f.key} />
        )}
      </Card>
    </div>
  );
}
