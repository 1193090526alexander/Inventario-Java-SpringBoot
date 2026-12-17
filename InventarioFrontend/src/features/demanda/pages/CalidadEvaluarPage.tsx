import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { Modal } from "../../../core/ui/Modal";
import { TextField } from "../../../core/ui/Field";
import { Table, type Column } from "../../../core/ui/Table";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { produccionApi } from "../api/produccionApi";
import type { ProduccionDTO } from "../../../core/api/types";
import { formatearCientifica } from "../../../core/utils/notacionCientifica";

function calidadPendiente(produccion: ProduccionDTO) {
  return produccion.calidades.find((c) => c.resultado === null) ?? null;
}

export function CalidadEvaluarPage() {
  const { notifyError } = useToast();
  const [producciones, setProducciones] = useState<ProduccionDTO[] | null>(null);
  const [cargando, setCargando] = useState(false);
  const [seleccionEvaluar, setSeleccionEvaluar] = useState<ProduccionDTO | null>(null);

  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      setProducciones(await produccionApi.listar());
    } catch (err) {
      notifyError(err, "No se pudieron cargar los análisis pendientes de evaluar");
    } finally {
      setCargando(false);
    }
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const pendientesEvaluar = (producciones ?? []).filter((p) => calidadPendiente(p) !== null);

  const columnas: Column<ProduccionDTO>[] = [
    { header: "OP", render: (p) => p.idop, mono: true },
    { header: "Lote", render: (p) => p.lote ?? "—", mono: true },
    { header: "Tipo de análisis", render: (p) => calidadPendiente(p)?.tipoAnalisis.nombre ?? "—" },
    { header: "Registrado por", render: (p) => calidadPendiente(p)?.usuarioanalisis ?? "—" },
    {
      header: "Fecha registro",
      render: (p) => {
        const c = calidadPendiente(p);
        return c ? new Date(c.fecharegistro).toLocaleString("es-CO") : "—";
      },
    },
    { header: "", render: (p) => <Button onClick={() => setSeleccionEvaluar(p)}>Evaluar</Button> },
  ];

  return (
    <div>
      <PageHeader eyebrow="Calidad" title="Evaluar" subtitle="Análisis ya registrados, esperando aceptar o rechazar el lote." />
      <Card>
        <CardHeader title="Pendientes de evaluar" subtitle={producciones ? `${pendientesEvaluar.length} en total` : undefined} />
        {cargando ? (
          <LoadingScreen label="Cargando…" />
        ) : pendientesEvaluar.length === 0 ? (
          <EmptyState title="No hay análisis pendientes de evaluar" />
        ) : (
          <Table rowKey={(p) => p.idop} rows={pendientesEvaluar} columns={columnas} />
        )}
      </Card>

      {seleccionEvaluar ? (
        <EvaluarModal produccion={seleccionEvaluar} onClose={() => setSeleccionEvaluar(null)} onCambio={cargar} />
      ) : null}
    </div>
  );
}

/** Evalúa el análisis pendiente: Aceptar genera el Kardex del lote,
 * Rechazar crea una producción nueva (otro idop) para repetir el proceso. */
function EvaluarModal({
  produccion,
  onClose,
  onCambio,
}: {
  produccion: ProduccionDTO;
  onClose: () => void;
  onCambio: () => void;
}) {
  const { notifySuccess, notifyError } = useToast();
  const [enviando, setEnviando] = useState<"ACEPTADA" | "RECHAZADA" | null>(null);
  const [fechavencimiento, setFechavencimiento] = useState("");
  const pendiente = calidadPendiente(produccion);
  const faltaVencimiento = !produccion.fechavencimiento;

  async function evaluar(resultado: "ACEPTADA" | "RECHAZADA") {
    if (resultado === "ACEPTADA" && faltaVencimiento && !fechavencimiento) return;
    setEnviando(resultado);
    try {
      const mensaje = await produccionApi.evaluarCalidad(
        produccion.idop,
        resultado,
        resultado === "ACEPTADA" && faltaVencimiento ? fechavencimiento : undefined,
      );
      notifySuccess(mensaje);
      onCambio();
      onClose();
    } catch (err) {
      notifyError(err, "No se pudo evaluar el análisis de calidad");
    } finally {
      setEnviando(null);
    }
  }

  return (
    <Modal open title={`Evaluar análisis — ${produccion.idop}`} onClose={onClose}>
      <div className="d-flex flex-column gap-3">
        {pendiente ? (
          <div className="d-flex flex-column gap-1 small">
            <span>
              <span className="text-secondary">Tipo: </span>
              {pendiente.tipoAnalisis.nombre}
            </span>
            <span>
              <span className="text-secondary">Esporas/ml: </span>
              <span className="mono">{formatearCientifica(pendiente.esporasml)}</span>
            </span>
            <span>
              <span className="text-secondary">UFC/ml: </span>
              <span className="mono">{formatearCientifica(pendiente.ufcml)}</span>
            </span>
            <span>
              <span className="text-secondary">Dilución: </span>
              <span className="mono">{pendiente.dilucion}</span>
            </span>
            <span>
              <span className="text-secondary">N° colonias: </span>
              <span className="mono">{pendiente.ncolonias}</span>
            </span>
            <span>
              <span className="text-secondary">N° colonias en dilución: </span>
              <span className="mono">{pendiente.ncoloniasdilucion}</span>
            </span>
            <span>
              <span className="text-secondary">Pureza: </span>
              <span className="mono">{pendiente.pureza}%</span>
            </span>
            {pendiente.observacion ? (
              <span>
                <span className="text-secondary">Observación: </span>
                {pendiente.observacion}
              </span>
            ) : null}
          </div>
        ) : null}
        <p className="small text-secondary mb-0">
          Si acepta, se genera el inventario del lote (reservado o disponible según cada línea). Si rechaza, se crea
          una producción nueva para repetir el proceso.
        </p>
        {faltaVencimiento ? (
          <TextField
            label="Fecha de vencimiento del lote"
            type="date"
            required
            hint="Esta producción se finalizó antes de esta actualización y no quedó con fecha de vencimiento; indíquela para poder aceptar el lote."
            value={fechavencimiento}
            onChange={(e) => setFechavencimiento(e.target.value)}
          />
        ) : null}
        <div className="d-flex gap-2">
          <Button variant="danger" onClick={() => evaluar("RECHAZADA")} busy={enviando === "RECHAZADA"} disabled={enviando !== null}>
            Rechazar
          </Button>
          <Button
            onClick={() => evaluar("ACEPTADA")}
            busy={enviando === "ACEPTADA"}
            disabled={enviando !== null || (faltaVencimiento && !fechavencimiento)}
          >
            Aceptar
          </Button>
        </div>
      </div>
    </Modal>
  );
}
