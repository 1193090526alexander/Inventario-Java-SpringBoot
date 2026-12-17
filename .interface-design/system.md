# Hexora — sistema de interfaz

## Dirección: "Planta de producción"
Herramienta densa y sobria para quien opera todo el día (producción, calidad, despacho).
El color de marca es **por empresa** (ConfiguracionEmpresa.color → `applyBrandColor` en
`src/core/branding.ts`), así que la identidad viene de la estructura, la tipografía y los
neutros, nunca de un hex fijo. Todo lo de marca lee `var(--accent*)`.

- **Un solo acento**, reservado para la acción principal, el ítem activo del menú y el estado.
  La barra superior, el sidebar y el hover de tablas son neutros.
- **Neutros fríos tipo acero:** lienzo `--bg #f4f5f6`, superficies `--surface #fff`,
  hueco/encabezado `--surface-alt #eceef0`. Texto en 3 niveles: `--text`, `--text-muted`, `--text-faint`.
- **Profundidad = anillo de 1px** (`--ring`, `--shadow-sm`). Sin sombras grandes ni degradados.
  Solo overlays (modales, menús, popovers) usan `--shadow-lg`.
- **Bordes** en rgba (`--border` 0.10, `--border-strong` 0.18), no hex sólido.
- **Radios:** 6px controles · 8px tarjetas/tablas · 12px modales.

## Tipografía
**Archivo** (elegida por el usuario 2026-10-13; token `--font-ui`, cuerpo 14px) + IBM Plex Mono
para todo número, código y rótulo técnico. `--font-body` sigue siendo IBM Plex Sans solo porque el
login congelado la usa; no usarla en la app.
Títulos 600 con tracking -0.01em. Rótulo técnico = `.label-tecnica`
(mono 10.5px, 500, mayúsculas, tracking 0.08em, `--text-faint`) para encabezados de tabla,
KPIs, grupos del menú y eyebrows. Source Serif 4 solo en login/landing.

## Componentes
- **Botón primario:** relleno `--accent`, texto `--accent-contrast`, 13px/600, padding 8×14, radio 6.
  Un solo primario por vista. Secundario = superficie + `--border-strong`. Peligro/advertencia =
  texto de color sobre superficie (relleno solo en hover). `:active` → `scale(0.97)`.
- **Tabla (`Table` / `.table-card .app-table`):** superficie con `--shadow-sm`, celdas 9.6×14px,
  encabezado mono en `--surface-alt`, hover gris leve (no de marca).
- **Badge:** rectángulo radio 6, 11px/600, punto de color. No píldora.
- **Menú lateral:** mismo fondo que el lienzo + borde derecho. Ítem activo = superficie blanca con
  anillo, texto `--text` 600, solo el icono en `--accent`. Cada ítem lleva su icono (navConfig).
- **Barra superior:** 52px, superficie blanca, borde inferior, marca = cuadrado 9px en `--accent` + "HEXORA" tracking 0.16em.
- **Firma — `EstadoAvance`** (`features/pedidos/components/EstadoAvance.tsx`): pista de 7 segmentos
  18×6px por el ciclo de la línea de pedido (PENDIENTE → EN_PRODUCCION → EN_CALIDAD → DISPONIBLE →
  EN_DESPACHO → ENVIADO → ENTREGADO). Hechos = acento al 50%, actual = acento pleno con halo,
  pendientes = hueco. CANCELADO = pista vacía + nombre en rojo. Usar donde se muestre el estado de una línea.

## Íconos del dominio (`core/ui/icons.tsx`)
Retícula 24px, trazo 1.75, puntas redondas, `currentColor`. **Firma: un único "punto de colonia"
relleno** (`<Colonia />`) por ícono. Set: IconPetri (cepas/catálogo), IconBacilo (especies),
IconFinca (clientes), IconCajaPedido (pedidos), IconDemandaFrasco (demanda), IconBiorreactor
(producción), IconMicroscopio (calidad), IconViales (kardex), IconCisterna (despachos).
Íconos nuevos del dominio deben seguir esa regla: 1 punto relleno, el resto en trazo.

## Gráficos (Kardex como referencia)
- Sin librería: barras HTML con `flex-grow` (clases `.kx-*` en bootstrap-overrides.css).
- **Estados de kardex con colores fijos** `--kx-disponible/reservado/despachado/vencido`
  (verde, ámbar, azul, rojo), NO derivados de la marca. Validados con el validador de dataviz.
- Barras apiladas con 2px de separación entre segmentos y extremos de radio 3px. Texto siempre en tokens de texto.
- Composición = barra al 100% + número héroe (mono 32px). La leyenda es también el filtro (`aria-pressed`).
- Por entidad = barras apiladas a escala del máximo; más de 8 se agrupan en "Otras N".
- Tooltip que sigue al mouse (`useTooltip`, `.kx-tooltip`) en cada marca.
- "Reloj de vencimiento": barra de vida restante en ventana de 60 días; ≤7 d crítico, ≤21 d advertencia,
  siempre con texto ("vence en 5 d").

## Pendiente de la dirección (no implementado aún)
- Contadores por ítem en el menú (requiere endpoint de conteos).
- Búsqueda global Ctrl K.
- Franja de KPIs (con un KPI héroe más grande) en Pedidos/Inicio.
