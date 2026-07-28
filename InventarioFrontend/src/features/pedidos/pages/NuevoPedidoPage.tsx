import { useCallback, useEffect, useMemo, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { Checkbox } from "../../../core/ui/Checkbox";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { ClienteSelect } from "../../clientes/components/ClienteSelect";
import { SedeSelect } from "../../sedes/components/SedeSelect";
import { sedesApi } from "../../sedes/api/sedesApi";
import { cepaClienteApi } from "../../cepacliente/api/cepaClienteApi";
import { DetalleRow } from "../components/DetalleRow";
import { pedidosApi } from "../api/pedidosApi";
import { configuracionEmpresaApi } from "../../demanda/api/configuracionEmpresaApi";
import { fechaMinimaEnvio } from "../utils/fechas";
import type { CepaDTO, SedeDTO } from "../../../core/api/types";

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
      </div>
    </div>
  );
}
