import { useCallback, useEffect, useRef, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Badge } from "../../../core/ui/Badge";
import { Table, type Column } from "../../../core/ui/Table";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { IconColumns } from "../../../core/ui/icons";
import { produccionApi } from "../api/produccionApi";
import type { CalidadDTO, ProduccionDTO } from "../../../core/api/types";
import { formatearCientifica } from "../../../core/utils/notacionCientifica";

interface FilaHistorial {
  calidad: CalidadDTO;
  cepa: string;
}

// OP, Lote y Resultado son fijas (siempre visibles); el resto se puede
// apagar/prender desde "Configurar columnas" para no saturar la tabla.
type ColumnaOpcional =
  | "cepa"
  | "tipoAnalisis"
  | "usuario"
  | "fecharegistro"
  | "esporasml"
  | "ufcml"
  | "dilucion"
  | "ncolonias"
  | "ncoloniasdilucion"
  | "pureza"
  | "observacion";

const COLUMNAS_OPCIONALES: { key: ColumnaOpcional; label: string }[] = [
  { key: "cepa", label: "Cepa" },
  { key: "tipoAnalisis", label: "Tipo de análisis" },
  { key: "usuario", label: "Registrado por" },
  { key: "fecharegistro", label: "Fecha registro" },
  { key: "esporasml", label: "Esporas/ml" },
  { key: "ufcml", label: "UFC/ml" },
  { key: "dilucion", label: "Dilución" },
  { key: "ncolonias", label: "N° colonias" },
  { key: "ncoloniasdilucion", label: "N° colonias en dilución" },
  { key: "pureza", label: "Pureza" },
  { key: "observacion", label: "Observación" },
];

const CLAVE_LOCALSTORAGE_COLUMNAS = "calidadColumnasVisibles";

function cargarColumnasGuardadas(): Set<ColumnaOpcional> {
  try {
    const guardado = localStorage.getItem(CLAVE_LOCALSTORAGE_COLUMNAS);
    if (guardado) return new Set(JSON.parse(guardado) as ColumnaOpcional[]);
  } catch {
    // localStorage no disponible o valor corrupto: usa el default de abajo.
  }
  return new Set(COLUMNAS_OPCIONALES.map((c) => c.key));
}

export function CalidadHistorialPage() {
  const { notifyError } = useToast();
  const [producciones, setProducciones] = useState<ProduccionDTO[] | null>(null);
  const [cargando, setCargando] = useState(false);
  const [columnasVisibles, setColumnasVisibles] = useState<Set<ColumnaOpcional>>(cargarColumnasGuardadas);
  const [selectorAbierto, setSelectorAbierto] = useState(false);
  const selectorRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    localStorage.setItem(CLAVE_LOCALSTORAGE_COLUMNAS, JSON.stringify([...columnasVisibles]));
  }, [columnasVisibles]);

  useEffect(() => {
    if (!selectorAbierto) return;
    function onClickFuera(e: MouseEvent) {
      if (selectorRef.current && !selectorRef.current.contains(e.target as Node)) {
        setSelectorAbierto(false);
      }
    }
    document.addEventListener("mousedown", onClickFuera);
    return () => document.removeEventListener("mousedown", onClickFuera);
  }, [selectorAbierto]);

  function toggleColumna(key: ColumnaOpcional) {
    setColumnasVisibles((prev) => {
      const next = new Set(prev);
      if (next.has(key)) next.delete(key);
      else next.add(key);
      return next;
    });
  }

  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      setProducciones(await produccionApi.listar());
    } catch (err) {
      notifyError(err, "No se pudo cargar el historial de análisis");
    } finally {
      setCargando(false);
    }
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const historial: FilaHistorial[] = (producciones ?? [])
    .flatMap((p) => p.calidades.map((c) => ({ calidad: c, cepa: p.cepa.idcepa })))
    .sort((a, b) => new Date(b.calidad.fecharegistro).getTime() - new Date(a.calidad.fecharegistro).getTime());

  const columnasOpcionalesDisponibles: Record<ColumnaOpcional, Column<FilaHistorial>> = {
    cepa: { header: "Cepa", render: (f) => f.cepa, mono: true },
    tipoAnalisis: { header: "Tipo de análisis", render: (f) => f.calidad.tipoAnalisis.nombre },
    usuario: { header: "Registrado por", render: (f) => f.calidad.usuarioanalisis },
    fecharegistro: { header: "Fecha registro", render: (f) => new Date(f.calidad.fecharegistro).toLocaleString("es-CO") },
    esporasml: { header: "Esporas/ml", render: (f) => formatearCientifica(f.calidad.esporasml), mono: true },
    ufcml: { header: "UFC/ml", render: (f) => formatearCientifica(f.calidad.ufcml), mono: true },
    dilucion: { header: "Dilución", render: (f) => f.calidad.dilucion, mono: true },
    ncolonias: { header: "N° colonias", render: (f) => f.calidad.ncolonias, mono: true },
    ncoloniasdilucion: { header: "N° colonias en dilución", render: (f) => f.calidad.ncoloniasdilucion, mono: true },
    pureza: { header: "Pureza (%)", render: (f) => f.calidad.pureza, mono: true },
    observacion: { header: "Observación", render: (f) => f.calidad.observacion ?? "—" },
  };

  const columnasHistorial: Column<FilaHistorial>[] = [
    { header: "OP", render: (f) => f.calidad.idop, mono: true },
    { header: "Lote", render: (f) => f.calidad.lote, mono: true },
    ...COLUMNAS_OPCIONALES.filter((c) => columnasVisibles.has(c.key)).map((c) => columnasOpcionalesDisponibles[c.key]),
    {
      header: "Resultado",
      render: (f) =>
        f.calidad.resultado === null ? (
          <Badge tone="warning">Pendiente</Badge>
        ) : f.calidad.resultado === "ACEPTADA" ? (
          <Badge tone="success">Aceptada</Badge>
        ) : (
          <Badge tone="critical">Rechazada</Badge>
        ),
    },
  ];

  return (
    <div>
      <PageHeader eyebrow="Calidad" title="Historial de análisis" subtitle="Todos los análisis de calidad registrados, con su resultado." />
      <Card>
        <CardHeader
          title="Análisis registrados"
          subtitle={producciones ? `${historial.length} en total` : undefined}
          actions={
            <div className="position-relative" ref={selectorRef}>
              <button
                type="button"
                className="btn btn-sm btn-link text-body p-1"
                aria-label="Configurar columnas"
                title="Configurar columnas"
                aria-expanded={selectorAbierto}
                onClick={() => setSelectorAbierto((v) => !v)}
              >
                <IconColumns size={18} />
              </button>
              {selectorAbierto ? (
                <div
                  className="position-absolute end-0 bg-body border rounded-3 shadow-sm p-3"
                  style={{ zIndex: 20, minWidth: 260, top: "100%" }}
                >
                  <p className="fw-semibold small mb-2">Columnas fijas</p>
                  <div className="d-flex flex-column gap-1 mb-3">
                    {["OP", "Lote", "Resultado"].map((fija) => (
                      <label key={fija} className="d-flex align-items-center gap-2 small text-secondary mb-0">
                        <input type="checkbox" checked disabled />
                        {fija}
                      </label>
                    ))}
                  </div>
                  <p className="fw-semibold small mb-2">Columnas opcionales</p>
                  <div className="d-flex flex-column gap-1" style={{ maxHeight: 240, overflowY: "auto" }}>
                    {COLUMNAS_OPCIONALES.map((c) => (
                      <label key={c.key} className="d-flex align-items-center gap-2 small mb-0">
                        <input
                          type="checkbox"
                          checked={columnasVisibles.has(c.key)}
                          onChange={() => toggleColumna(c.key)}
                        />
                        {c.label}
                      </label>
                    ))}
                  </div>
                </div>
              ) : null}
            </div>
          }
        />
        {cargando ? (
          <LoadingScreen label="Cargando…" />
        ) : historial.length === 0 ? (
          <EmptyState title="No hay análisis de calidad" description="Todavía no se ha registrado ningún análisis." />
        ) : (
          <Table rowKey={(f) => f.calidad.idcalidad} rows={historial} columns={columnasHistorial} />
        )}
      </Card>
    </div>
  );
}
