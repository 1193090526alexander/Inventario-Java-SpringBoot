import { useCallback, useEffect, useMemo, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField, SelectField } from "../../../core/ui/Field";
import { Checkbox } from "../../../core/ui/Checkbox";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { ClienteSelect } from "../../clientes/components/ClienteSelect";
import { SedeSelect } from "../../sedes/components/SedeSelect";
import { sedesApi } from "../../sedes/api/sedesApi";
import { cepaClienteApi } from "../../cepacliente/api/cepaClienteApi";
import { cepasApi } from "../../cepas/api/cepasApi";
import { profesionalApi } from "../../demanda/api/profesionalApi";
import { DetalleRow } from "../components/DetalleRow";
import { pedidosApi } from "../api/pedidosApi";
import { configuracionEmpresaApi } from "../../demanda/api/configuracionEmpresaApi";
import { fechaMinimaEnvio } from "../utils/fechas";
import type { CepaDTO, ProfesionalDTO, SedeDTO } from "../../../core/api/types";

interface FilaDetalle {
  uid: number;
  idcepa: string;
  cantidad: number;
}

let contadorFilas = 0;

export function NuevoPedidoPage() {
  const { notifySuccess, notifyError } = useToast();
  const { hasRole, idclienteFinca } = useAuth();
  const esCliente = hasRole("CLIENTE");

  // Solo ADMIN/USUARIO puede crear una reserva interna (sin cliente, a cargo
  // de un empleado) — un CLIENTE siempre crea pedidos de su propia finca.
  const [modo, setModo] = useState<"cliente" | "interna">("cliente");

  const [idcliente, setIdcliente] = useState(esCliente ? idclienteFinca ?? "" : "");
  const [cargandoCliente, setCargandoCliente] = useState(false);
  const [sedes, setSedes] = useState<SedeDTO[]>([]);
  const [cepasAsignadas, setCepasAsignadas] = useState<CepaDTO[]>([]);

  const [idsede, setIdsede] = useState("");
  const [fechaenvio, setFechaenvio] = useState("");
  const [pedidoanticipado, setPedidoanticipado] = useState(false);
  const [enviosparciales, setEnviosparciales] = useState(false);
  const [filas, setFilas] = useState<FilaDetalle[]>([{ uid: ++contadorFilas, idcepa: "", cantidad: 1 }]);
  const [guardando, setGuardando] = useState(false);
  const [litrosPorLote, setLitrosPorLote] = useState<number | null>(null);

  const fechaMinima = useMemo(() => fechaMinimaEnvio(), []);

  useEffect(() => {
    configuracionEmpresaApi
      .consultar()
      .then((c) => setLitrosPorLote(c.litrosporlote))
      .catch((err) => notifyError(err, "No se pudo cargar la configuración de litros por lote"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const cargarCliente = useCallback(
    async (cliente: string) => {
      if (!cliente) {
        setSedes([]);
        setCepasAsignadas([]);
        return;
      }
      setCargandoCliente(true);
      try {
        const [sedesCliente, cepasCliente] = await Promise.all([
          sedesApi.listarPorCliente(cliente),
          cepaClienteApi.listarPorCliente(cliente),
        ]);
        setSedes(sedesCliente);
        setCepasAsignadas(cepasCliente);
      } catch (err) {
        notifyError(err, "No se pudo cargar la información del cliente");
      } finally {
        setCargandoCliente(false);
      }
    },
    [notifyError],
  );

  useEffect(() => {
    cargarCliente(idcliente);
    setIdsede("");
    setFilas([{ uid: ++contadorFilas, idcepa: "", cantidad: 1 }]);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [idcliente]);

  function actualizarFila(uid: number, cambios: Partial<FilaDetalle>) {
    setFilas((prev) => prev.map((f) => (f.uid === uid ? { ...f, ...cambios } : f)));
  }

  function agregarFila() {
    setFilas((prev) => [...prev, { uid: ++contadorFilas, idcepa: "", cantidad: 1 }]);
  }

  function quitarFila(uid: number) {
    setFilas((prev) => prev.filter((f) => f.uid !== uid));
  }

  function opcionesPara(uid: number): CepaDTO[] {
    const usadasEnOtrasFilas = new Set(filas.filter((f) => f.uid !== uid && f.idcepa).map((f) => f.idcepa));
    return cepasAsignadas.filter((c) => !usadasEnOtrasFilas.has(c.idcepa));
  }

  const detallesValidos = filas.every((f) => f.idcepa && f.cantidad > 0 && (!litrosPorLote || f.cantidad <= litrosPorLote));
  const puedeEnviar = idcliente && idsede && fechaenvio && filas.length > 0 && detallesValidos && Boolean(litrosPorLote);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!puedeEnviar) return;
    setGuardando(true);
    try {
      const mensaje = await pedidosApi.registrar({
        idcliente,
        idsede,
        fechaenvio,
        pedidoanticipado,
        enviosparciales,
        detalles: filas.map((f) => ({ idcepa: f.idcepa, cantidad: f.cantidad })),
      });
      notifySuccess(mensaje);
      setIdsede("");
      setFechaenvio("");
      setPedidoanticipado(false);
      setEnviosparciales(false);
      setFilas([{ uid: ++contadorFilas, idcepa: "", cantidad: 1 }]);
    } catch (err) {
      notifyError(err, "No se pudo registrar el pedido");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="Pedidos"
        title="Nuevo pedido"
        subtitle="El id lo asigna el sistema (P26-0001…). La fecha de envío debe ser mayor a 12 días desde hoy."
      />

      <div className="d-flex flex-column gap-4" style={{ maxWidth: 780 }}>
        {esCliente ? null : (
          <div className="btn-group" role="group" aria-label="Tipo de pedido">
            <Button type="button" variant={modo === "cliente" ? "primary" : "secondary"} onClick={() => setModo("cliente")}>
              Pedido de cliente
            </Button>
            <Button type="button" variant={modo === "interna" ? "primary" : "secondary"} onClick={() => setModo("interna")}>
              Reserva interna (sin cliente)
            </Button>
          </div>
        )}

        {modo === "interna" && !esCliente ? (
          <ReservaInternaForm litrosPorLote={litrosPorLote} />
        ) : (
          <>
            {esCliente ? null : (
              <Card>
                <CardHeader title="Cliente" />
                <ClienteSelect value={idcliente} onChange={(id) => setIdcliente(id)} />
              </Card>
            )}

            {!idcliente ? (
          <EmptyState title="Selecciona un cliente para continuar" description="Se cargarán sus sedes y las cepas que tiene permitidas." />
        ) : cargandoCliente ? (
          <LoadingScreen label="Cargando sedes y cepas del cliente…" />
        ) : (
          <form onSubmit={handleSubmit} className="d-flex flex-column gap-4">
            <Card>
              <CardHeader title="Entrega" />
              <div className="d-flex flex-column gap-3">
                <SedeSelect sedes={sedes} value={idsede} onChange={setIdsede} />
                <TextField
                  label="Fecha de envío"
                  type="date"
                  required
                  min={fechaMinima}
                  value={fechaenvio}
                  onChange={(e) => setFechaenvio(e.target.value)}
                  hint={`Debe ser posterior al ${fechaMinima}`}
                />
                <div className="d-flex gap-3 flex-wrap">
                  <Checkbox
                    label="Pedido anticipado"
                    checked={pedidoanticipado}
                    onChange={(e) => setPedidoanticipado(e.target.checked)}
                  />
                  <Checkbox
                    label="Permite envíos parciales"
                    checked={enviosparciales}
                    onChange={(e) => setEnviosparciales(e.target.checked)}
                  />
                </div>
              </div>
            </Card>

            <Card>
              <CardHeader
                title="Cepas del pedido"
                subtitle={
                  cepasAsignadas.length === 0
                    ? "Este cliente no tiene cepas asignadas todavía"
                    : litrosPorLote
                      ? `Cada cepa solo puede aparecer una vez · máximo ${litrosPorLote} por línea`
                      : "Esta empresa todavía no tiene configurado el máximo de litros por lote (Empresa → Configuración)"
                }
                actions={
                  <Button type="button" variant="secondary" onClick={agregarFila} disabled={cepasAsignadas.length === 0 || filas.length >= cepasAsignadas.length}>
                    + Agregar cepa
                  </Button>
                }
              />

              {cepasAsignadas.length === 0 ? (
                <EmptyState
                  title="Sin cepas asignadas"
                  description="Ve a “Cepas por cliente” y asígnale al menos una cepa activa antes de crear el pedido."
                />
              ) : (
                <div className="d-flex flex-column gap-3">
                  {filas.map((fila) => (
                    <DetalleRow
                      key={fila.uid}
                      idcepa={fila.idcepa}
                      cantidad={fila.cantidad}
                      opciones={opcionesPara(fila.uid)}
                      onChangeCepa={(idcepa) => actualizarFila(fila.uid, { idcepa })}
                      onChangeCantidad={(cantidad) => actualizarFila(fila.uid, { cantidad })}
                      onRemove={() => quitarFila(fila.uid)}
                      removable={filas.length > 1}
                      max={litrosPorLote}
                    />
                  ))}
                </div>
              )}
            </Card>

            <Button type="submit" busy={guardando} disabled={!puedeEnviar}>
              Registrar pedido
            </Button>
          </form>
        )}
          </>
        )}
      </div>
    </div>
  );
}

interface FilaReservaInterna {
  uid: number;
  idcepa: string;
}

let contadorFilasReserva = 0;

/** Reserva interna: sin cliente ni sede, a cargo de un empleado — se elige
 * empleado, una o varias cepas (sin repetir) y fecha de envío; en cada línea
 * la cantidad siempre es el litrosporlote configurado para la empresa (el
 * backend la exige exacta). Al aceptarse, cada línea queda PENDIENTE igual
 * que un pedido de cliente, así que aparece en Demanda para enviarla a
 * producción o reservarla contra stock existente. */
function ReservaInternaForm({ litrosPorLote }: { litrosPorLote: number | null }) {
  const { notifySuccess, notifyError } = useToast();
  const [profesionales, setProfesionales] = useState<ProfesionalDTO[]>([]);
  const [cepas, setCepas] = useState<CepaDTO[]>([]);
  const [cargando, setCargando] = useState(true);
  const [idempleado, setIdempleado] = useState("");
  const [fechaenvio, setFechaenvio] = useState("");
  const [filas, setFilas] = useState<FilaReservaInterna[]>([{ uid: ++contadorFilasReserva, idcepa: "" }]);
  const [guardando, setGuardando] = useState(false);

  const fechaMinima = useMemo(() => fechaMinimaEnvio(), []);

  useEffect(() => {
    setCargando(true);
    Promise.all([profesionalApi.listar(), cepasApi.listar()])
      .then(([profesionalesData, cepasData]) => {
        setProfesionales(profesionalesData);
        setCepas(cepasData.filter((c) => c.estado));
      })
      .catch((err) => notifyError(err, "No se pudieron cargar los empleados o las cepas"))
      .finally(() => setCargando(false));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  function actualizarFila(uid: number, idcepa: string) {
    setFilas((prev) => prev.map((f) => (f.uid === uid ? { ...f, idcepa } : f)));
  }

  function agregarFila() {
    setFilas((prev) => [...prev, { uid: ++contadorFilasReserva, idcepa: "" }]);
  }

  function quitarFila(uid: number) {
    setFilas((prev) => prev.filter((f) => f.uid !== uid));
  }

  function opcionesPara(uid: number): CepaDTO[] {
    const usadasEnOtrasFilas = new Set(filas.filter((f) => f.uid !== uid && f.idcepa).map((f) => f.idcepa));
    return cepas.filter((c) => !usadasEnOtrasFilas.has(c.idcepa));
  }

  const detallesValidos = filas.length > 0 && filas.every((f) => f.idcepa);
  const puedeEnviar = Boolean(idempleado && fechaenvio && detallesValidos && litrosPorLote);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!puedeEnviar || !litrosPorLote) return;
    setGuardando(true);
    try {
      const mensaje = await pedidosApi.registrarReservaInterna({
        idempleado,
        fechaenvio,
        detalles: filas.map((f) => ({ idcepa: f.idcepa, cantidad: litrosPorLote })),
      });
      notifySuccess(mensaje);
      setIdempleado("");
      setFechaenvio("");
      setFilas([{ uid: ++contadorFilasReserva, idcepa: "" }]);
    } catch (err) {
      notifyError(err, "No se pudo registrar la reserva interna");
    } finally {
      setGuardando(false);
    }
  }

  if (cargando) return <LoadingScreen label="Cargando empleados y cepas…" />;

  if (cepas.length === 0) {
    return <EmptyState title="Sin cepas registradas" description="Registra al menos una cepa activa antes de crear una reserva interna." />;
  }

  return (
    <form onSubmit={handleSubmit} className="d-flex flex-column gap-4">
      <Card>
        <CardHeader
          title="Reserva interna"
          subtitle="Sin cliente ni sede: en cada línea la cantidad siempre es el máximo de litros por lote configurado para la empresa."
        />
        <div className="d-flex flex-column gap-3">
          <SelectField label="Empleado a cargo" required value={idempleado} onChange={(e) => setIdempleado(e.target.value)}>
            <option value="">Seleccione…</option>
            {profesionales.map((p) => (
              <option key={p.id} value={p.id}>
                {p.nombreCompleto}
              </option>
            ))}
          </SelectField>
          <TextField
            label="Fecha de envío"
            type="date"
            required
            min={fechaMinima}
            value={fechaenvio}
            onChange={(e) => setFechaenvio(e.target.value)}
            hint={`Debe ser posterior al ${fechaMinima}`}
          />
        </div>
      </Card>

      <Card>
        <CardHeader
          title="Cepas de la reserva"
          subtitle={
            litrosPorLote
              ? `Cada cepa solo puede aparecer una vez · ${litrosPorLote} L por línea`
              : "Esta empresa todavía no tiene configurado el máximo de litros por lote (Empresa → Configuración)"
          }
          actions={
            <Button type="button" variant="secondary" onClick={agregarFila} disabled={filas.length >= cepas.length}>
              + Agregar cepa
            </Button>
          }
        />
        <div className="d-flex flex-column gap-3">
          {filas.map((fila) => (
            <div key={fila.uid} className="d-flex align-items-end gap-2">
              <div className="flex-grow-1">
                <SelectField label="Cepa" required value={fila.idcepa} onChange={(e) => actualizarFila(fila.uid, e.target.value)}>
                  <option value="">Seleccione…</option>
                  {opcionesPara(fila.uid).map((c) => (
                    <option key={c.idcepa} value={c.idcepa}>
                      {c.idcepa}
                      {c.especie?.nombre ? ` — ${c.especie.nombre}` : ""}
                    </option>
                  ))}
                </SelectField>
              </div>
              {filas.length > 1 ? (
                <Button type="button" variant="ghost" onClick={() => quitarFila(fila.uid)}>
                  Quitar
                </Button>
              ) : null}
            </div>
          ))}
        </div>
      </Card>

      <Button type="submit" busy={guardando} disabled={!puedeEnviar}>
        Registrar reserva interna
      </Button>
    </form>
  );
}
