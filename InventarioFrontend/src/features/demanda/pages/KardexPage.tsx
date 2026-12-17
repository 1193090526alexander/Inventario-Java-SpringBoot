import { useCallback, useEffect, useMemo, useRef, useState, type MouseEvent, type ReactNode } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Badge } from "../../../core/ui/Badge";
import { Button } from "../../../core/ui/Button";
import { SelectField } from "../../../core/ui/Field";
import { Table, type Column } from "../../../core/ui/Table";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { clientesApi } from "../../clientes/api/clientesApi";
import { cepasApi } from "../../cepas/api/cepasApi";
import { kardexApi } from "../api/kardexApi";
import type { CepaDTO, ClienteDTO, KardexDTO, TipoKardex } from "../../../core/api/types";

const TONE_BY_TIPO: Record<TipoKardex, "success" | "gold" | "info" | "critical"> = {
  DISPONIBLE: "success",
  RESERVADO: "gold",
  DESPACHADO: "info",
  VENCIDO: "critical",
};

/** Un color fijo por estado (tokens --kx-* de theme.css), el mismo en los
 * tres gráficos: el color sigue a la entidad, nunca a su posición. */
const COLOR_BY_TIPO: Record<TipoKardex, string> = {
  DISPONIBLE: "var(--kx-disponible)",
  RESERVADO: "var(--kx-reservado)",
  DESPACHADO: "var(--kx-despachado)",
  VENCIDO: "var(--kx-vencido)",
};

const NOMBRE_TIPO: Record<TipoKardex, string> = {
  DISPONIBLE: "Disponible",
  RESERVADO: "Reservado",
  DESPACHADO: "Despachado",
  VENCIDO: "Vencido",
};

const TIPOS_KARDEX: TipoKardex[] = ["DISPONIBLE", "RESERVADO", "DESPACHADO", "VENCIDO"];

const MAX_CEPAS_VISIBLES = 8;
const MAX_LOTES_POR_VENCER = 6;
/** Ventana del "reloj de vencimiento": un lote con 60 días o más de vida
 * llena la barra completa. */
const VENTANA_VENCIMIENTO_DIAS = 60;

const FILTROS_VACIOS = { tipoKardex: "", idcliente: "", idcepa: "" };

type PorTipo = Record<TipoKardex, number>;

const formato = new Intl.NumberFormat("es-CO");

function sumarPorTipo(registros: KardexDTO[]): PorTipo {
  const acc: PorTipo = { DISPONIBLE: 0, RESERVADO: 0, DESPACHADO: 0, VENCIDO: 0 };
  for (const k of registros) acc[k.tipoKardex] += k.cantidad;
  return acc;
}

function porcentaje(valor: number, total: number) {
  return total > 0 ? Math.round((valor / total) * 100) : 0;
}

/** Tooltip que sigue al mouse dentro del contenedor del gráfico. */
function useTooltip() {
  const contenedor = useRef<HTMLDivElement>(null);
  const [tip, setTip] = useState<{ x: number; y: number; contenido: ReactNode } | null>(null);
  const mostrar = (e: MouseEvent, contenido: ReactNode) => {
    const rect = contenedor.current?.getBoundingClientRect();
    if (!rect) return;
    setTip({ x: e.clientX - rect.left, y: e.clientY - rect.top, contenido });
  };
  const ocultar = () => setTip(null);
  const nodo = tip ? (
    <div className="kx-tooltip" style={{ left: tip.x, top: tip.y }} role="status">
      {tip.contenido}
    </div>
  ) : null;
  return { contenedor, mostrar, ocultar, nodo };
}

function DesgloseTooltip({ titulo, porTipo }: { titulo: string; porTipo: PorTipo }) {
  const total = TIPOS_KARDEX.reduce((acc, t) => acc + porTipo[t], 0);
  return (
    <>
      <div className="mono fw-semibold mb-1">{titulo}</div>
      {TIPOS_KARDEX.filter((t) => porTipo[t] > 0).map((t) => (
        <div key={t} className="d-flex align-items-center gap-2">
          <span className="kx-muestra" style={{ background: COLOR_BY_TIPO[t] }} />
          <span className="flex-grow-1 text-secondary">{NOMBRE_TIPO[t]}</span>
          <span className="mono">{formato.format(porTipo[t])}</span>
        </div>
      ))}
      <div className="d-flex justify-content-between mt-1 pt-1" style={{ borderTop: "1px solid var(--border)" }}>
        <span className="text-secondary">Total</span>
        <span className="mono fw-semibold">{formato.format(total)}</span>
      </div>
    </>
  );
}

/** Lo primero que se lee: cuántas unidades hay y cómo se reparten por
 * estado, en una sola barra al 100% (una barra apilada compara las partes
 * de un todo mejor que un donut). La leyenda también es el filtro de
 * estado: pulsar un estado filtra la tabla y atenúa el resto de la barra. */
function ComposicionInventario({
  porTipo,
  lotes,
  seleccionado,
  onSeleccionar,
}: {
  porTipo: PorTipo;
  lotes: number;
  seleccionado: string;
  onSeleccionar: (tipo: TipoKardex) => void;
}) {
  const total = TIPOS_KARDEX.reduce((acc, t) => acc + porTipo[t], 0);
  const enBodega = porTipo.DISPONIBLE + porTipo.RESERVADO;
  const { contenedor, mostrar, ocultar, nodo } = useTooltip();

  return (
    <Card>
      <div className="d-flex flex-wrap align-items-end justify-content-between gap-3 mb-3">
        <div>
          <span className="label-tecnica d-block mb-2">Unidades en kardex</span>
          <span className="kx-hero">{formato.format(total)}</span>
          <span className="text-secondary ms-2">
            en {lotes} lote{lotes === 1 ? "" : "s"}
          </span>
        </div>
        <div className="text-end">
          <span className="label-tecnica d-block mb-1">En bodega</span>
          <span className="mono fw-semibold" style={{ fontSize: "1.125rem" }}>
            {formato.format(enBodega)}
          </span>
          <span className="text-secondary small ms-1">disponible + reservado</span>
        </div>
      </div>

      {total === 0 ? (
        <p className="text-secondary small mb-0">Sin unidades con los filtros actuales.</p>
      ) : (
        <>
          <div ref={contenedor} className="position-relative mb-2">
            <div className={["kx-pila", seleccionado ? "kx-atenuado" : ""].join(" ")}>
              {TIPOS_KARDEX.filter((t) => porTipo[t] > 0).map((t) => (
                <span
                  key={t}
                  className={["kx-seg", seleccionado === t ? "kx-foco" : ""].join(" ")}
                  style={{ flexGrow: porTipo[t], background: COLOR_BY_TIPO[t] }}
                  onMouseMove={(e) =>
                    mostrar(
                      e,
                      <>
                        <div className="fw-semibold">{NOMBRE_TIPO[t]}</div>
                        <div>
                          <span className="mono">{formato.format(porTipo[t])}</span>
                          <span className="text-secondary"> unidades · {porcentaje(porTipo[t], total)}%</span>
                        </div>
                      </>,
                    )
                  }
                  onMouseLeave={ocultar}
                />
              ))}
            </div>
            {nodo}
          </div>
          <div className="kx-leyenda" role="group" aria-label="Filtrar por estado">
            {TIPOS_KARDEX.map((t) => (
              <button
                key={t}
                type="button"
                className="kx-leyenda-item"
                aria-pressed={seleccionado === t}
                onClick={() => onSeleccionar(t)}
              >
                <span className="kx-muestra" style={{ background: COLOR_BY_TIPO[t] }} />
                <span className="small fw-medium">{NOMBRE_TIPO[t]}</span>
                <span className="mono small fw-semibold">{formato.format(porTipo[t])}</span>
                <span />
                <span className="text-secondary" style={{ fontSize: "0.75rem" }}>
                  {porcentaje(porTipo[t], total)}% del total
                </span>
              </button>
            ))}
          </div>
        </>
      )}
    </Card>
  );
}

interface FilaCepa {
  idcepa: string;
  especie?: string;
  porTipo: PorTipo;
  total: number;
}

/** Inventario por cepa: barras apiladas por estado, a escala del total de la
 * cepa más grande (así se compara cantidad entre cepas Y cuánto de cada
 * una sigue en bodega). Más de {@link MAX_CEPAS_VISIBLES} cepas se agrupan
 * en "Otras" en vez de inventar colores nuevos. Pulsar una fila filtra. */
function InventarioPorCepa({
  filas,
  seleccionada,
  onSeleccionar,
}: {
  filas: FilaCepa[];
  seleccionada: string;
  onSeleccionar: (idcepa: string) => void;
}) {
  const { contenedor, mostrar, ocultar, nodo } = useTooltip();
  const visibles = filas.slice(0, MAX_CEPAS_VISIBLES);
  const resto = filas.slice(MAX_CEPAS_VISIBLES);
  const otras: FilaCepa | null = resto.length
    ? {
        idcepa: `Otras ${resto.length}`,
        porTipo: TIPOS_KARDEX.reduce(
          (acc, t) => ({ ...acc, [t]: resto.reduce((s, f) => s + f.porTipo[t], 0) }),
          { DISPONIBLE: 0, RESERVADO: 0, DESPACHADO: 0, VENCIDO: 0 } as PorTipo,
        ),
        total: resto.reduce((s, f) => s + f.total, 0),
      }
    : null;
  const max = Math.max(1, ...filas.map((f) => f.total), otras?.total ?? 0);

  const barra = (f: FilaCepa) => (
    <div className="kx-pila delgada" style={{ width: `${(f.total / max) * 100}%` }}>
      {TIPOS_KARDEX.filter((t) => f.porTipo[t] > 0).map((t) => (
        <span key={t} className="kx-seg" style={{ flexGrow: f.porTipo[t], background: COLOR_BY_TIPO[t] }} />
      ))}
    </div>
  );

  return (
    <Card className="h-100">
      <CardHeader
        title="Inventario por cepa"
        subtitle={filas.length ? `${filas.length} cepa${filas.length === 1 ? "" : "s"} · ordenadas por unidades` : undefined}
      />
      {filas.length === 0 ? (
        <p className="text-secondary small mb-0">Sin datos para graficar con los filtros actuales.</p>
      ) : (
        <div ref={contenedor} className="position-relative d-flex flex-column" style={{ gap: 2 }}>
          {visibles.map((f) => (
            <button
              key={f.idcepa}
              type="button"
              className="kx-fila"
              aria-pressed={seleccionada === f.idcepa}
              aria-label={`${f.idcepa}: ${f.total} unidades. Filtrar por esta cepa`}
              onClick={() => onSeleccionar(f.idcepa)}
              onMouseMove={(e) => mostrar(e, <DesgloseTooltip titulo={f.idcepa} porTipo={f.porTipo} />)}
              onMouseLeave={ocultar}
            >
              <span className="text-truncate">
                <span className="mono fw-semibold small">{f.idcepa}</span>
                {f.especie ? (
                  <span className="d-block text-secondary fst-italic text-truncate" style={{ fontSize: "0.75rem" }}>
                    {f.especie}
                  </span>
                ) : null}
              </span>
              {barra(f)}
              <span className="mono small fw-semibold text-end">{formato.format(f.total)}</span>
            </button>
          ))}
          {otras ? (
            <div
              className="kx-fila"
              onMouseMove={(e) => mostrar(e, <DesgloseTooltip titulo={otras.idcepa + " cepas"} porTipo={otras.porTipo} />)}
              onMouseLeave={ocultar}
            >
              <span className="small text-secondary">{otras.idcepa} cepas</span>
              {barra(otras)}
              <span className="mono small text-secondary text-end">{formato.format(otras.total)}</span>
            </div>
          ) : null}
          {nodo}
        </div>
      )}
    </Card>
  );
}

function diasHasta(fecha: string) {
  const hoy = new Date();
  hoy.setHours(0, 0, 0, 0);
  const objetivo = new Date(fecha);
  objetivo.setHours(0, 0, 0, 0);
  return Math.round((objetivo.getTime() - hoy.getTime()) / 86_400_000);
}

/** Urgencia de un lote según los días que le quedan: el color va siempre
 * acompañado del texto ("vence en 5 días"), nunca solo. */
function urgencia(dias: number) {
  if (dias < 0) return { color: "var(--critical-text)", texto: `venció hace ${-dias} d` };
  if (dias === 0) return { color: "var(--critical-text)", texto: "vence hoy" };
  if (dias <= 7) return { color: "var(--critical-text)", texto: `vence en ${dias} d` };
  if (dias <= 21) return { color: "var(--warning-text)", texto: `vence en ${dias} d` };
  return { color: "var(--text-faint)", texto: `vence en ${dias} d` };
}

/** Los bioinsumos son producto vivo con fecha de vencimiento: los lotes que
 * siguen en bodega (disponibles o reservados) y vencen antes son los que
 * hay que despachar primero. Cada fila lleva un "reloj" — cuánta vida le
 * queda al lote sobre una ventana de {@link VENTANA_VENCIMIENTO_DIAS} días. */
function ProximosAVencer({ lotes }: { lotes: KardexDTO[] }) {
  const enBodega = lotes
    .filter((k) => (k.tipoKardex === "DISPONIBLE" || k.tipoKardex === "RESERVADO") && k.fechavencimiento)
    .map((k) => ({ k, dias: diasHasta(k.fechavencimiento) }))
    .sort((a, b) => a.dias - b.dias);
  const urgentes = enBodega.filter((l) => l.dias <= 7).length;

  return (
    <Card className="h-100">
      <CardHeader
        title="Próximos a vencer"
        subtitle={
          enBodega.length
            ? urgentes
              ? `${urgentes} lote${urgentes === 1 ? "" : "s"} vence${urgentes === 1 ? "" : "n"} en 7 días o menos`
              : "Ningún lote vence en los próximos 7 días"
            : undefined
        }
      />
      {enBodega.length === 0 ? (
        <p className="text-secondary small mb-0">No hay lotes en bodega con los filtros actuales.</p>
      ) : (
        <div className="d-flex flex-column gap-3">
          {enBodega.slice(0, MAX_LOTES_POR_VENCER).map(({ k, dias }) => {
            const u = urgencia(dias);
            const vida = Math.max(0, Math.min(1, dias / VENTANA_VENCIMIENTO_DIAS));
            return (
              <div key={k.idkardex} className="d-grid" style={{ gap: 6 }}>
                <div className="d-flex align-items-baseline gap-2">
                  <span className="mono small fw-semibold">{k.cepa.idcepa}</span>
                  <span className="mono text-secondary" style={{ fontSize: "0.75rem" }}>
                    lote {k.lote}
                  </span>
                  <span className="mono small ms-auto">{formato.format(k.cantidad)} u</span>
                </div>
                <div className="d-flex align-items-center gap-2">
                  <div className="kx-reloj flex-grow-1" aria-hidden="true">
                    <span style={{ width: `${Math.max(vida * 100, dias <= 0 ? 0 : 3)}%`, background: u.color }} />
                  </div>
                  <span className="small fw-medium text-end" style={{ color: dias <= 21 ? u.color : "var(--text-muted)", minWidth: 104 }}>
                    {u.texto}
                  </span>
                </div>
              </div>
            );
          })}
          {enBodega.length > MAX_LOTES_POR_VENCER ? (
            <p className="text-secondary small mb-0">
              +{enBodega.length - MAX_LOTES_POR_VENCER} lotes más en bodega, con vencimiento posterior.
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

  const todos = kardex ?? [];
  const coincideCliente = (k: KardexDTO) => !filtros.idcliente || k.idcliente === filtros.idcliente;
  const coincideCepa = (k: KardexDTO) => !filtros.idcepa || k.cepa.idcepa === filtros.idcepa;
  const coincideTipo = (k: KardexDTO) => !filtros.tipoKardex || k.tipoKardex === filtros.tipoKardex;

  const filtrado = todos.filter((k) => coincideCliente(k) && coincideCepa(k) && coincideTipo(k));

  // Cada gráfico ignora el filtro que él mismo controla: así, al elegir un
  // estado o una cepa, el resto sigue visible (atenuado o sin resaltar) y se
  // puede cambiar de selección sin limpiar primero.
  const baseComposicion = todos.filter((k) => coincideCliente(k) && coincideCepa(k));
  const baseCepas = todos.filter((k) => coincideCliente(k) && coincideTipo(k));

  const filasCepa: FilaCepa[] = Object.values(
    baseCepas.reduce<Record<string, KardexDTO[]>>((acc, k) => {
      (acc[k.cepa.idcepa] ??= []).push(k);
      return acc;
    }, {}),
  )
    .map((registros) => {
      const porTipo = sumarPorTipo(registros);
      return {
        idcepa: registros[0].cepa.idcepa,
        especie: registros[0].cepa.especie?.nombre,
        porTipo,
        total: TIPOS_KARDEX.reduce((acc, t) => acc + porTipo[t], 0),
      };
    })
    .sort((a, b) => b.total - a.total);

  const alternar = (campo: "tipoKardex" | "idcepa", valor: string) =>
    setFiltros((f) => ({ ...f, [campo]: f[campo] === valor ? "" : valor }));

  const columnas: Column<KardexDTO>[] = [
    { header: "Lote", render: (k) => k.lote, mono: true },
    { header: "Cepa", render: (k) => k.cepa.idcepa, mono: true },
    { header: "Cantidad", render: (k) => k.cantidad, mono: true },
    { header: "Tipo", render: (k) => <Badge tone={TONE_BY_TIPO[k.tipoKardex]}>{NOMBRE_TIPO[k.tipoKardex]}</Badge> },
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

  const hayFiltros = Boolean(filtros.tipoKardex || filtros.idcliente || filtros.idcepa);

  return (
    <div>
      <PageHeader eyebrow="Inventario" title="Kardex" subtitle="Lotes disponibles, reservados, despachados o vencidos." />

      <div className="row g-3 align-items-end mb-4">
        <div className="col-12 col-sm-4 col-lg-3">
          <SelectField label="Estado" value={filtros.tipoKardex} onChange={(e) => setFiltros((f) => ({ ...f, tipoKardex: e.target.value }))}>
            <option value="">Todos</option>
            {TIPOS_KARDEX.map((t) => (
              <option key={t} value={t}>
                {NOMBRE_TIPO[t]}
              </option>
            ))}
          </SelectField>
        </div>
        <div className="col-12 col-sm-4 col-lg-3">
          <SelectField label="Finca" value={filtros.idcliente} onChange={(e) => setFiltros((f) => ({ ...f, idcliente: e.target.value }))}>
            <option value="">Todas</option>
            {clientes.map((c) => (
              <option key={c.idcliente} value={c.idcliente}>
                {c.finca}
              </option>
            ))}
          </SelectField>
        </div>
        <div className="col-12 col-sm-3 col-lg-3">
          <SelectField label="Cepa" value={filtros.idcepa} onChange={(e) => setFiltros((f) => ({ ...f, idcepa: e.target.value }))}>
            <option value="">Todas</option>
            {cepas.map((c) => (
              <option key={c.idcepa} value={c.idcepa}>
                {c.idcepa}
              </option>
            ))}
          </SelectField>
        </div>
        <div className="col-12 col-sm-1 col-lg-3">
          <Button type="button" variant="ghost" onClick={() => setFiltros(FILTROS_VACIOS)} disabled={!hayFiltros}>
            Limpiar
          </Button>
        </div>
      </div>

      {cargando ? null : (
        <>
          <ComposicionInventario
            porTipo={sumarPorTipo(baseComposicion)}
            lotes={baseComposicion.length}
            seleccionado={filtros.tipoKardex}
            onSeleccionar={(t) => alternar("tipoKardex", t)}
          />
          <div className="row g-4">
            <div className="col-12 col-xl-7">
              <InventarioPorCepa filas={filasCepa} seleccionada={filtros.idcepa} onSeleccionar={(c) => alternar("idcepa", c)} />
            </div>
            <div className="col-12 col-xl-5">
              <ProximosAVencer lotes={filtrado} />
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
