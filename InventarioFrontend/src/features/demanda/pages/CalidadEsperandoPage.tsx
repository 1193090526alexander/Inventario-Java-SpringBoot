import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { Modal } from "../../../core/ui/Modal";
import { SelectField, TextField } from "../../../core/ui/Field";
import { Table, type Column } from "../../../core/ui/Table";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { produccionApi } from "../api/produccionApi";
import { tipoAnalisisApi } from "../api/tipoAnalisisApi";
import type { ProduccionDTO, TipoAnalisisDTO } from "../../../core/api/types";

export function CalidadEsperandoPage() {
  const { notifyError } = useToast();
  const [producciones, setProducciones] = useState<ProduccionDTO[] | null>(null);
  const [cargando, setCargando] = useState(false);
  const [seleccionRegistrar, setSeleccionRegistrar] = useState<ProduccionDTO | null>(null);

  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      setProducciones(await produccionApi.listar());
    } catch (err) {
      notifyError(err, "No se pudieron cargar las producciones enviadas a calidad");
    } finally {
      setCargando(false);
    }
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  // calidades.length === 0: una producción que ya tuvo un análisis (aceptado
  // o rechazado) queda cerrada para siempre, no vuelve a pedir uno nuevo.
  const esperandoAnalisis = (producciones ?? []).filter(
    (p) => p.estadoProduccion.nombre === "TERMINADA" && p.enviadoACalidad && p.calidades.length === 0,
  );

  const columnas: Column<ProduccionDTO>[] = [
    { header: "OP", render: (p) => p.idop, mono: true },
    { header: "Lote", render: (p) => p.lote ?? "—", mono: true },
    { header: "Cepa", render: (p) => p.cepa.idcepa, mono: true },
    {
      header: "Enviado a calidad",
      render: (p) => (p.fechaEnvioCalidad ? new Date(p.fechaEnvioCalidad).toLocaleString("es-CO") : "—"),
    },
    { header: "", render: (p) => <Button onClick={() => setSeleccionRegistrar(p)}>Registrar análisis</Button> },
  ];

  return (
    <div>
      <PageHeader
        eyebrow="Calidad"
        title="Esperando registro de análisis"
        subtitle="Producciones ya enviadas a calidad que todavía no tienen un análisis registrado."
      />
      <Card>
        <CardHeader title="Producciones" subtitle={producciones ? `${esperandoAnalisis.length} en total` : undefined} />
        {cargando ? (
          <LoadingScreen label="Cargando…" />
        ) : esperandoAnalisis.length === 0 ? (
          <EmptyState title="No hay producciones esperando análisis" />
        ) : (
          <Table rowKey={(p) => p.idop} rows={esperandoAnalisis} columns={columnas} />
        )}
      </Card>

      {seleccionRegistrar ? (
        <RegistrarAnalisisModal produccion={seleccionRegistrar} onClose={() => setSeleccionRegistrar(null)} onCambio={cargar} />
      ) : null}
    </div>
  );
}

/** TERMINADA + enviada a calidad -> registra los resultados de laboratorio
 * de un análisis; queda "pendiente" (sin resultado) hasta que se evalúe. */
function RegistrarAnalisisModal({
  produccion,
  onClose,
  onCambio,
}: {
  produccion: ProduccionDTO;
  onClose: () => void;
  onCambio: () => void;
}) {
  const { notifySuccess, notifyError } = useToast();
  const [tipos, setTipos] = useState<TipoAnalisisDTO[]>([]);
  const [idtipoanalisis, setIdtipoanalisis] = useState("");
  const [esporasml, setEsporasml] = useState("");
  const [ufcml, setUfcml] = useState("");
  const [dilucion, setDilucion] = useState("");
  const [ncolonias, setNcolonias] = useState("");
  const [ncoloniasdilucion, setNcoloniasdilucion] = useState("");
  const [pureza, setPureza] = useState("");
  const [observacion, setObservacion] = useState("");
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    tipoAnalisisApi
      .listar()
      .then(setTipos)
      .catch((err) => notifyError(err, "No se pudieron cargar los tipos de análisis"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const completo =
    idtipoanalisis &&
    esporasml !== "" &&
    ufcml !== "" &&
    dilucion.trim().length > 0 &&
    ncolonias !== "" &&
    ncoloniasdilucion !== "" &&
    pureza !== "";

  async function confirmar() {
    if (!completo) return;
    setEnviando(true);
    try {
      const mensaje = await produccionApi.registrarAnalisisCalidad(produccion.idop, {
        idtipoanalisis,
        esporasml: Number(esporasml),
        ufcml: Number(ufcml),
        dilucion: dilucion.trim(),
        ncolonias: Number(ncolonias),
        ncoloniasdilucion: Number(ncoloniasdilucion),
        pureza: Number(pureza),
        observacion: observacion.trim() || undefined,
      });
      notifySuccess(mensaje);
      onCambio();
      onClose();
    } catch (err) {
      notifyError(err, "No se pudo registrar el análisis de calidad");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal open title={`Registrar análisis — ${produccion.idop}`} onClose={onClose}>
      <div className="d-flex flex-column gap-3">
        <SelectField label="Tipo de análisis" required value={idtipoanalisis} onChange={(e) => setIdtipoanalisis(e.target.value)}>
          <option value="">Seleccione…</option>
          {tipos.map((t) => (
            <option key={t.idtipoanalisis} value={t.idtipoanalisis}>
              {t.nombre}
            </option>
          ))}
        </SelectField>
        <div className="row g-3">
          <div className="col-6">
            <TextField
              label="Esporas/ml"
              type="number"
              required
              value={esporasml}
              onChange={(e) => setEsporasml(e.target.value)}
            />
          </div>
          <div className="col-6">
            <TextField label="UFC/ml" type="number" required value={ufcml} onChange={(e) => setUfcml(e.target.value)} />
          </div>
        </div>
        <TextField label="Dilución" required value={dilucion} onChange={(e) => setDilucion(e.target.value)} />
        <div className="row g-3">
          <div className="col-6">
            <TextField
              label="N° colonias"
              type="number"
              required
              value={ncolonias}
              onChange={(e) => setNcolonias(e.target.value)}
            />
          </div>
          <div className="col-6">
            <TextField
              label="N° colonias en dilución"
              type="number"
              required
              value={ncoloniasdilucion}
              onChange={(e) => setNcoloniasdilucion(e.target.value)}
            />
          </div>
        </div>
        <TextField label="Pureza (%)" type="number" required value={pureza} onChange={(e) => setPureza(e.target.value)} />
        <TextField
          label="Observación"
          hint="Opcional"
          value={observacion}
          onChange={(e) => setObservacion(e.target.value)}
        />
        <Button onClick={confirmar} busy={enviando} disabled={!completo}>
          Registrar análisis
        </Button>
      </div>
    </Modal>
  );
}
