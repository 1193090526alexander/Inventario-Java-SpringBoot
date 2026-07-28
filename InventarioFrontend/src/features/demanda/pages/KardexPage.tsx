import { useCallback, useEffect, useMemo, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Badge } from "../../../core/ui/Badge";
import { Button } from "../../../core/ui/Button";
import { SelectField } from "../../../core/ui/Field";
import { Table, type Column } from "../../../core/ui/Table";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { IconCheckCircle, IconLayers, IconTruck, IconAlertCircle } from "../../../core/ui/icons";
import { clientesApi } from "../../clientes/api/clientesApi";
import { cepasApi } from "../../cepas/api/cepasApi";
import { kardexApi } from "../api/kardexApi";
import type { CepaDTO, ClienteDTO, KardexDTO, TipoKardex } from "../../../core/api/types";

const TONE_BY_TIPO: Record<TipoKardex, "success" | "accent" | "info" | "critical"> = {
  DISPONIBLE: "success",
  RESERVADO: "accent",
  DESPACHADO: "info",
  VENCIDO: "critical",
};

const COLOR_BY_TIPO: Record<TipoKardex, string> = {
  DISPONIBLE: "var(--success-text)",
  RESERVADO: "var(--accent)",
  DESPACHADO: "var(--info-text)",
  VENCIDO: "var(--critical-text)",
};

const BG_BY_TIPO: Record<TipoKardex, string> = {
  DISPONIBLE: "var(--success-bg)",
  RESERVADO: "var(--accent-soft)",
  DESPACHADO: "var(--info-bg)",
  VENCIDO: "var(--critical-bg)",
};

const ICON_BY_TIPO: Record<TipoKardex, (props: { size?: number }) => React.JSX.Element> = {
  DISPONIBLE: IconCheckCircle,
  RESERVADO: IconLayers,
  DESPACHADO: IconTruck,
  VENCIDO: IconAlertCircle,
};

const TIPOS_KARDEX: TipoKardex[] = ["DISPONIBLE", "RESERVADO", "DESPACHADO", "VENCIDO"];

// Paleta que se recicla por cepa en el gráfico de barras — para que cada
// barra se distinga de la de al lado en vez de que todas salgan del mismo
// color (como pasaba antes, todas en var(--accent)).
const PALETA_CEPAS = [
  "var(--accent)",
  "var(--gold)",
  "var(--info-text)",
  "var(--critical-text)",
  "var(--navy)",
  "var(--success-text)",
];

const MAX_BARRAS_VISIBLES = 8;

const FILTROS_VACIOS = { tipoKardex: "", idcliente: "", idcepa: "" };

interface BarraDatos {
  label: string;
  valor: number;
  color: string;
}

/** Cuatro números de un vistazo antes de bajar a los gráficos — cuánto hay
 * de cada estado, con el mismo ícono/tono que ya usa la tabla de abajo para
 * que el color siga significando lo mismo en toda la pantalla. */
function TarjetaEstado({ tipo, valor, total }: { tipo: TipoKardex; valor: number; total: number }) {
  const Icono = ICON_BY_TIPO[tipo];
  const porcentaje = total > 0 ? Math.round((valor / total) * 100) : 0;
  return (
    <div className="col-6 col-lg-3">
      <Card className="h-100 mb-0">
        <div className="d-flex align-items-start justify-content-between gap-3">
          <div>
            <p className="text-secondary small text-uppercase mb-1" style={{ letterSpacing: "0.05em" }}>
              {tipo.charAt(0) + tipo.slice(1).toLowerCase()}
            </p>
            <p className="mono fw-semibold mb-0" style={{ fontSize: "1.75rem", lineHeight: 1 }}>
              {valor}
            </p>
            <p className="text-secondary small mb-0 mt-1">{total > 0 ? `${porcentaje}% del total` : "Sin unidades"}</p>
          </div>
          <span
            className="d-inline-flex align-items-center justify-content-center rounded-3 flex-shrink-0"
            style={{ width: 42, height: 42, background: BG_BY_TIPO[tipo], color: COLOR_BY_TIPO[tipo] }}
            aria-hidden="true"
          >
            <Icono size={20} />
          </span>
        </div>
      </Card>
    </div>
  );
}

/** Distribución por estado: pocas categorías con significado semántico
 * (disponible/reservado/...), así que un donut + leyenda comunica la
 * proporción del total mejor que barras. Anillo SVG de verdad (en vez del
 * conic-gradient anterior) para que los bordes salgan limpios en cualquier
 * zoom, con transición animada y resalte al pasar el mouse por la leyenda. */
function DonutChart({ titulo, datos }: { titulo: string; datos: BarraDatos[] }) {
  const [resaltado, setResaltado] = useState<string | null>(null);
  const total = datos.reduce((acc, d) => acc + d.valor, 0);

  const radio = 46;
  const circunferencia = 2 * Math.PI * radio;
  let acumulado = 0;
  const segmentos = datos.map((d) => {
    const porcentaje = total > 0 ? d.valor / total : 0;
    const largo = porcentaje * circunferencia;
    const segmento = { ...d, porcentaje: porcentaje * 100, largo, offset: -acumulado };
    acumulado += largo;
    return segmento;
  });

  return (
    <Card>
      <CardHeader title={titulo} subtitle={total > 0 ? `${total} unidades` : undefined} />
      {total === 0 ? (
        <p className="text-secondary small mb-0">Sin datos para graficar con los filtros actuales.</p>
      ) : (
        <div className="d-flex align-items-center gap-4 flex-wrap">
          <div style={{ width: 148, height: 148, flex: "none", position: "relative" }}>
            <svg viewBox="0 0 120 120" width={148} height={148} style={{ transform: "rotate(-90deg)" }}>
              <circle cx="60" cy="60" r={radio} fill="none" stroke="var(--surface-alt)" strokeWidth={16} />
              {segmentos.map((s) => (
                <circle
                  key={s.label}
                  cx="60"
                  cy="60"
                  r={radio}
                  fill="none"
                  stroke={s.color}
                  strokeWidth={resaltado === s.label ? 19 : 16}
                  strokeDasharray={`${s.largo} ${circunferencia - s.largo}`}
                  strokeDashoffset={s.offset}
                  strokeLinecap={segmentos.length > 1 ? "butt" : "round"}
                  opacity={resaltado && resaltado !== s.label ? 0.35 : 1}
                  style={{ transition: "stroke-dasharray 0.6s ease, stroke-width 0.15s ease, opacity 0.15s ease" }}
                  onMouseEnter={() => setResaltado(s.label)}
                  onMouseLeave={() => setResaltado(null)}
                />
              ))}
            </svg>
            <div
              style={{
                position: "absolute",
                inset: 0,
                borderRadius: "50%",
                display: "flex",
                flexDirection: "column",
                alignItems: "center",
                justifyContent: "center",
                pointerEvents: "none",
              }}
            >
              <span className="mono fw-semibold" style={{ fontSize: "1.3rem", lineHeight: 1 }}>
                {resaltado ? datos.find((d) => d.label === resaltado)?.valor : total}
              </span>
              <span
                className="text-secondary"
                style={{ fontSize: "0.62rem", letterSpacing: "0.05em", textTransform: "uppercase", marginTop: 3 }}
              >
                {resaltado ? resaltado.toLowerCase() : "unidades"}
              </span>
            </div>
          </div>
          <div className="d-flex flex-column gap-2" style={{ minWidth: 170, flex: "1 1 170px" }}>
            {segmentos.map((s) => (
              <div
                key={s.label}
                className="d-flex align-items-center gap-2 rounded-2 px-1 py-1"
                style={{
                  cursor: "default",
                  background: resaltado === s.label ? "var(--surface-alt)" : "transparent",
                  transition: "background 0.15s ease",
                }}
                onMouseEnter={() => setResaltado(s.label)}
                onMouseLeave={() => setResaltado(null)}
              >
                <span style={{ width: 10, height: 10, borderRadius: "50%", background: s.color, flex: "none" }} />
                <span className="small flex-grow-1">{s.label}</span>
                <span className="mono small fw-semibold">{s.valor}</span>
                <span className="text-secondary small" style={{ width: 42, textAlign: "right" }}>
                  {s.porcentaje.toFixed(0)}%
                </span>
              </div>
            ))}
          </div>
        </div>
      )}
    </Card>
  );
}

/** Distribución por cepa: la lista puede crecer sin límite fijo, así que
 * barras horizontales ordenadas de mayor a menor siguen siendo lo más
 * legible (un donut se satura rápido con muchas categorías). Se recorta a
 * las top {@link MAX_BARRAS_VISIBLES} para que la tarjeta no crezca sin
 * control cuando hay muchas cepas distintas en kardex. */
function BarChart({ titulo, datos }: { titulo: string; datos: BarraDatos[] }) {
  const [resaltado, setResaltado] = useState<string | null>(null);
  const visibles = datos.slice(0, MAX_BARRAS_VISIBLES);
  const restantes = datos.length - visibles.length;
  const max = Math.max(1, ...datos.map((d) => d.valor));
  const total = datos.reduce((acc, d) => acc + d.valor, 0);
  return (
    <Card>
      <CardHeader
        title={titulo}
        subtitle={total > 0 ? `${total} unidades en ${datos.length} cepa${datos.length === 1 ? "" : "s"}` : undefined}
      />
      {datos.length === 0 ? (
        <p className="text-secondary small mb-0">Sin datos para graficar con los filtros actuales.</p>
      ) : (
        <div className="d-flex flex-column gap-3">
          {visibles.map((d) => (
            <div
              key={d.label}
              className="d-flex flex-column gap-1 rounded-2 px-1 py-1"
              style={{ background: resaltado === d.label ? "var(--surface-alt)" : "transparent", transition: "background 0.15s ease" }}
              onMouseEnter={() => setResaltado(d.label)}
              onMouseLeave={() => setResaltado(null)}
            >
              <div className="d-flex align-items-baseline justify-content-between">
                <span className="mono small fw-semibold">{d.label}</span>
                <span className="small text-secondary">
                  <span className="mono fw-semibold text-body">{d.valor}</span>{" "}
                  <span className="mono">{total > 0 ? ((d.valor / total) * 100).toFixed(0) : 0}%</span> del total
                </span>
              </div>
              <div
                style={{
                  height: 12,
                  borderRadius: 999,
                  background: "var(--surface-alt)",
                  border: "1px solid var(--border)",
                  overflow: "hidden",
                }}
              >
                <div
                  style={{
                    width: `${(d.valor / max) * 100}%`,
                    height: "100%",
                    borderRadius: 999,
                    background: `linear-gradient(90deg, ${d.color}cc, ${d.color})`,
                    boxShadow: resaltado === d.label ? `0 0 0 1px ${d.color}` : "none",
                    transition: "width 0.5s ease, box-shadow 0.15s ease",
                  }}
                />
              </div>
            </div>
          ))}
          {restantes > 0 ? (
            <p className="text-secondary small mb-0 mt-1">
              +{restantes} cepa{restantes === 1 ? "" : "s"} más con movimientos, no mostradas aquí (top {MAX_BARRAS_VISIBLES}).
            </p>
          ) : null}
        </div>
      )}
    </Card>
  );
}

export function KardexPage() {
  const { notifyError } = useToast();
  const [kardex, setKardex] = useState<KardexDTO[] | null>(null);
  const [clientes, setClientes] = useState<ClienteDTO[]>([]);
  const [cepas, setCepas] = useState<CepaDTO[]>([]);
  const [cargando, setCargando] = useState(false);
  const [filtros, setFiltros] = useState(FILTROS_VACIOS);

  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      const [todoKardex, todosClientes, todasCepas] = await Promise.all([
        kardexApi.listar(),
        clientesApi.listar(),
        cepasApi.listar(),
      ]);
      setKardex(todoKardex);
      setClientes(todosClientes);
      setCepas(todasCepas);
    } catch (err) {
      notifyError(err, "No se pudo cargar el kardex");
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

  const filtrado = (kardex ?? []).filter(
    (k) =>
      (!filtros.tipoKardex || k.tipoKardex === filtros.tipoKardex) &&
      (!filtros.idcliente || k.idcliente === filtros.idcliente) &&
      (!filtros.idcepa || k.cepa.idcepa === filtros.idcepa),
  );

  const datosPorTipo: BarraDatos[] = TIPOS_KARDEX.map((tipo) => ({
    label: tipo,
    valor: filtrado.filter((k) => k.tipoKardex === tipo).reduce((acc, k) => acc + k.cantidad, 0),
    color: COLOR_BY_TIPO[tipo],
  })).filter((d) => d.valor > 0);

  const datosPorCepa: BarraDatos[] = Object.values(
    filtrado.reduce<Record<string, BarraDatos>>((acc, k) => {
      const idcepa = k.cepa.idcepa;
      if (!acc[idcepa]) acc[idcepa] = { label: idcepa, valor: 0, color: PALETA_CEPAS[Object.keys(acc).length % PALETA_CEPAS.length] };
      acc[idcepa].valor += k.cantidad;
      return acc;
    }, {}),
  ).sort((a, b) => b.valor - a.valor);

  const totalFiltrado = filtrado.reduce((acc, k) => acc + k.cantidad, 0);

  const columnas: Column<KardexDTO>[] = [
    { header: "Lote", render: (k) => k.lote, mono: true },
    { header: "Cepa", render: (k) => k.cepa.idcepa, mono: true },
    { header: "Cantidad", render: (k) => k.cantidad, mono: true },
    { header: "Tipo", render: (k) => <Badge tone={TONE_BY_TIPO[k.tipoKardex]}>{k.tipoKardex}</Badge> },
    { header: "Pedido", render: (k) => k.idpedido ?? "—", mono: true },
    { header: "Finca", render: (k) => (k.idcliente ? nombreFinca(k.idcliente) : "—") },
    {
      header: "Vencimiento",
      render: (k) => (k.fechavencimiento ? new Date(k.fechavencimiento).toLocaleDateString("es-CO") : "—"),
    },
    {
      header: "Despacho máx.",
      render: (k) => (k.fechamaximadespacho ? new Date(k.fechamaximadespacho).toLocaleDateString("es-CO") : "—"),
    },
  ];

  return (
    <div>
      <PageHeader eyebrow="Kardex" title="Kardex" subtitle="Ledger de inventario: lotes disponibles, reservados, despachados o vencidos." />

      <Card>
        <CardHeader title="Filtros" />
        <div className="row g-3 align-items-end">
          <div className="col-12 col-sm-4">
            <SelectField
              label="Estado"
              value={filtros.tipoKardex}
              onChange={(e) => setFiltros((f) => ({ ...f, tipoKardex: e.target.value }))}
            >
              <option value="">Todos</option>
              {TIPOS_KARDEX.map((t) => (
                <option key={t} value={t}>
                  {t}
                </option>
              ))}
            </SelectField>
          </div>
          <div className="col-12 col-sm-4">
            <SelectField
              label="Cliente"
              value={filtros.idcliente}
              onChange={(e) => setFiltros((f) => ({ ...f, idcliente: e.target.value }))}
            >
              <option value="">Todos</option>
              {clientes.map((c) => (
                <option key={c.idcliente} value={c.idcliente}>
                  {c.finca}
                </option>
              ))}
            </SelectField>
          </div>
          <div className="col-12 col-sm-3">
            <SelectField
              label="Cepa"
              value={filtros.idcepa}
              onChange={(e) => setFiltros((f) => ({ ...f, idcepa: e.target.value }))}
            >
              <option value="">Todas</option>
              {cepas.map((c) => (
                <option key={c.idcepa} value={c.idcepa}>
                  {c.idcepa}
                </option>
              ))}
            </SelectField>
          </div>
          <div className="col-12 col-sm-1">
            <Button
              type="button"
              variant="ghost"
              onClick={() => setFiltros(FILTROS_VACIOS)}
              disabled={!filtros.tipoKardex && !filtros.idcliente && !filtros.idcepa}
            >
              Limpiar
            </Button>
          </div>
        </div>
      </Card>

      {cargando ? null : (
        <>
          <div className="row g-3 mb-1">
            {TIPOS_KARDEX.map((tipo) => (
              <TarjetaEstado
                key={tipo}
                tipo={tipo}
                valor={filtrado.filter((k) => k.tipoKardex === tipo).reduce((acc, k) => acc + k.cantidad, 0)}
                total={totalFiltrado}
              />
            ))}
          </div>

          <div className="row g-4 mb-1">
            <div className="col-12 col-lg-6">
              <DonutChart titulo="Cantidad por estado" datos={datosPorTipo} />
            </div>
            <div className="col-12 col-lg-6">
              <BarChart titulo="Cantidad por cepa" datos={datosPorCepa} />
            </div>
          </div>
        </>
      )}

      <Card>
        <CardHeader title="Movimientos de inventario" subtitle={kardex ? `${filtrado.length} de ${kardex.length}` : undefined} />
        {cargando ? (
          <LoadingScreen label="Cargando kardex…" />
        ) : filtrado.length === 0 ? (
          <EmptyState
            title="No hay movimientos de kardex"
            description={kardex && kardex.length > 0 ? "Ningún registro coincide con los filtros." : "Todavía no se ha generado inventario desde ninguna producción."}
          />
        ) : (
          <Table rowKey={(k) => k.idkardex} rows={filtrado} columns={columnas} />
        )}
      </Card>
    </div>
  );
}
