import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { Checkbox } from "../../../core/ui/Checkbox";
import { Badge } from "../../../core/ui/Badge";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { ClienteSelect } from "../../clientes/components/ClienteSelect";
import { cepasApi } from "../../cepas/api/cepasApi";
import { cepaClienteApi } from "../api/cepaClienteApi";
import type { CepaDTO } from "../../../core/api/types";

export function CepaClientePage() {
  const { notifySuccess, notifyError } = useToast();

  const [idcliente, setIdcliente] = useState("");
  const [todasLasCepas, setTodasLasCepas] = useState<CepaDTO[] | null>(null);
  const [asignadas, setAsignadas] = useState<Set<string>>(new Set());
  const [seleccionadas, setSeleccionadas] = useState<Set<string>>(new Set());
  const [cargando, setCargando] = useState(false);
  const [guardando, setGuardando] = useState(false);

  const cargarDatosCliente = useCallback(
    async (cliente: string) => {
      if (!cliente) {
        setTodasLasCepas(null);
        setAsignadas(new Set());
        setSeleccionadas(new Set());
        return;
      }
      setCargando(true);
      try {
        const [cepas, cepasCliente] = await Promise.all([cepasApi.listar(), cepaClienteApi.listarPorCliente(cliente)]);
        setTodasLasCepas(cepas);
        setAsignadas(new Set(cepasCliente.map((c) => c.idcepa)));
        setSeleccionadas(new Set());
      } catch (err) {
        notifyError(err, "No se pudieron cargar las cepas del cliente");
      } finally {
        setCargando(false);
      }
    },
    [notifyError],
  );

  useEffect(() => {
    cargarDatosCliente(idcliente);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [idcliente]);

  function toggle(idcepa: string) {
    setSeleccionadas((prev) => {
      const next = new Set(prev);
      if (next.has(idcepa)) {
        next.delete(idcepa);
      } else {
        next.add(idcepa);
      }
      return next;
    });
  }

  async function handleAsignar() {
    if (!idcliente || seleccionadas.size === 0) return;
    setGuardando(true);
    try {
      const mensaje = await cepaClienteApi.asignar(idcliente, Array.from(seleccionadas));
      notifySuccess(mensaje);
      cargarDatosCliente(idcliente);
    } catch (err) {
      notifyError(err, "No se pudieron asignar las cepas");
    } finally {
      setGuardando(false);
    }
  }

  const activas = (todasLasCepas ?? []).filter((c) => c.estado);

  return (
    <div>
      <PageHeader
        eyebrow="Clientes"
        title="Cepas por cliente"
        subtitle="Marca con checkbox las cepas activas que este cliente puede pedir. Solo se pueden elegir cepas activas."
      />

      <div className="d-flex flex-column gap-4">
        <Card>
          <CardHeader title="Cliente" />
          <ClienteSelect value={idcliente} onChange={(id) => setIdcliente(id)} />
        </Card>

        <Card>
          <CardHeader
            title="Cepas disponibles"
            subtitle={idcliente ? "Las ya asignadas aparecen marcadas y bloqueadas." : "Selecciona un cliente primero"}
            actions={
              idcliente ? (
                <Button onClick={handleAsignar} busy={guardando} disabled={seleccionadas.size === 0}>
                  Asignar {seleccionadas.size > 0 ? `(${seleccionadas.size})` : ""}
                </Button>
              ) : null
            }
          />

          {!idcliente ? (
            <EmptyState title="Selecciona un cliente" description="Elige un cliente para ver y asignarle cepas." />
          ) : cargando ? (
            <LoadingScreen label="Cargando cepas…" />
          ) : activas.length === 0 ? (
            <EmptyState title="No hay cepas activas" description="Registra y activa cepas en el catálogo primero." />
          ) : (
            <div className="row row-cols-1 row-cols-md-2 row-cols-xl-3 g-2">
              {activas.map((cepa) => {
                const yaAsignada = asignadas.has(cepa.idcepa);
                return (
                  <div key={cepa.idcepa} className="col">
                    <div className="border rounded-3 p-2 h-100">
                      <Checkbox
                        checked={yaAsignada || seleccionadas.has(cepa.idcepa)}
                        disabled={yaAsignada}
                        onChange={() => toggle(cepa.idcepa)}
                        label={
                          <span className="d-flex align-items-center gap-2">
                            <span className="mono">{cepa.idcepa}</span>
                            {yaAsignada ? <Badge tone="accent">Asignada</Badge> : null}
                          </span>
                        }
                        description={cepa.especie?.nombre}
                      />
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </Card>
      </div>
    </div>
  );
}
