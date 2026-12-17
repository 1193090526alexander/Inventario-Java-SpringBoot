import {
  IconGrid,
  IconPin,
  IconLink,
  IconUser,
  IconPlusCircle,
  IconClipboardList,
  IconCheckCircle,
  IconInbox,
  IconHistory,
  IconBuilding,
  IconPetri,
  IconBacilo,
  IconFinca,
  IconCajaPedido,
  IconDemandaFrasco,
  IconBiorreactor,
  IconMicroscopio,
  IconViales,
  IconCisterna,
} from "../core/ui/icons";

const IconDemanda = IconDemandaFrasco;
const IconProduccion = IconBiorreactor;
const IconKardex = IconViales;
const IconCalidad = IconMicroscopio;

export const NAV_GROUPS = [
  {
    label: "Catálogo",
    icon: IconPetri,
    items: [
      { to: "/especies", label: "Especies", icon: IconBacilo, description: "Catálogo base de especies biológicas." },
      { to: "/cepas", label: "Cepas", icon: IconPetri, description: "Cepas asociadas a cada especie." },
    ],
  },
  {
    label: "Clientes",
    icon: IconFinca,
    items: [
      { to: "/clientes", label: "Clientes", icon: IconFinca, description: "Fincas registradas y su información." },
      { to: "/sedes", label: "Sedes", icon: IconPin, description: "Sedes de entrega de cada finca." },
      { to: "/cepas-cliente", label: "Cepas por cliente", icon: IconLink, description: "Cepas asignadas a cada finca." },
      { to: "/usuarios-finca", label: "Usuarios de finca", icon: IconUser, description: "Cuentas con rol CLIENTE por finca." },
    ],
  },
  {
    label: "Pedidos",
    icon: IconCajaPedido,
    items: [
      { to: "/pedidos/nuevo", label: "Nuevo pedido", icon: IconPlusCircle, description: "Crea un pedido para una finca." },
      { to: "/pedidos", label: "Pedidos", icon: IconClipboardList, description: "Consulta y gestiona los pedidos." },
    ],
  },
  {
    label: "Demanda",
    icon: IconDemanda,
    items: [
      { to: "/demanda", label: "Demanda", icon: IconDemanda, description: "Cepas pendientes de surtir por pedidos anticipados." },
    ],
  },
  {
    label: "Producción",
    icon: IconProduccion,
    items: [
      { to: "/produccion", label: "Producción", icon: IconProduccion, description: "Órdenes de producción y su avance." },
    ],
  },
  {
    label: "Calidad",
    icon: IconCalidad,
    items: [
      { to: "/calidad-esperando", label: "Esperando análisis", icon: IconInbox, description: "Producciones enviadas a calidad sin análisis registrado." },
      { to: "/calidad-evaluar", label: "Evaluar", icon: IconCheckCircle, description: "Análisis registrados, pendientes de aceptar o rechazar." },
      { to: "/calidad-historial", label: "Historial", icon: IconHistory, description: "Todos los análisis de calidad registrados." },
    ],
  },
  {
    label: "Kardex",
    icon: IconKardex,
    items: [
      { to: "/kardex", label: "Kardex", icon: IconKardex, description: "Ledger de inventario: disponible, reservado, despachado o vencido." },
    ],
  },
  {
    label: "Despachos",
    icon: IconCisterna,
    items: [
      { to: "/despachos", label: "Despachos", icon: IconCisterna, description: "Prepara, valida y despacha pedidos 100% disponibles en Kardex." },
      { to: "/transportadoras", label: "Transportadoras", icon: IconLink, description: "Empresas transportadoras y sus sedes." },
    ],
  },
  {
    label: "Empresa",
    icon: IconBuilding,
    items: [
      { to: "/configuracion", label: "Configuración", icon: IconGrid, description: "Litros por lote y métodos de producción de la empresa." },
      { to: "/empleados", label: "Empleados", icon: IconUser, description: "Cuentas de tu equipo (Usuario, Producción, Calidad)." },
    ],
  },
];

/** Único grupo que ve un SUPERADMIN (personal de HEXORA) — no forma parte
 * de NAV_GROUPS porque no es un módulo que una empresa pueda habilitar. */
export const PLATAFORMA_GROUP = {
  label: "Plataforma",
  icon: IconBuilding,
  items: [
    { to: "/empresas", label: "Empresas", icon: IconBuilding, description: "Empresas registradas y sus módulos habilitados." },
  ],
};

/**
 * Único lugar donde se decide qué grupos del menú ve la sesión actual —
 * AppLayout (sidebar) e InicioPage (tarjetas de "todo a lo que tienes
 * acceso") deben mostrar exactamente lo mismo, así que ambos llaman esta
 * función en vez de repetir la lógica.
 *
 * - SUPERADMIN: solo "Plataforma" (no opera el negocio de ninguna empresa).
 * - CLIENTE: solo "Pedidos" (como ya era).
 * - PRODUCCION: solo "Demanda" y "Producción" — encerrado igual que CLIENTE,
 *   pero para esos dos módulos (ver [[cliente-role-scope]] y App.tsx).
 * - CALIDAD: solo "Calidad" y "Kardex" (Kardex en solo lectura, forzado en
 *   el backend — ver SecurityConfig.java).
 * - Sin idempresa en el token (cuentas ADMIN/USUARIO de antes de que
 *   existiera el concepto de empresa): todos los grupos, sin filtrar —
 *   comportamiento idéntico al de antes de esta funcionalidad.
 * - Con idempresa: solo los grupos habilitados para esa empresa
 *   (`modulosHabilitados`, todavía `null` mientras se está cargando).
 */
export function resolveGrupos(opts: {
  isSuperAdmin: boolean;
  esCliente: boolean;
  esProduccion: boolean;
  esCalidad: boolean;
  idempresa: string | null;
  modulosHabilitados: string[] | null;
}): typeof NAV_GROUPS {
  if (opts.isSuperAdmin) {
    return [PLATAFORMA_GROUP];
  }
  if (opts.esCliente) {
    return NAV_GROUPS.filter((g) => g.label === "Pedidos");
  }
  if (opts.esProduccion) {
    return NAV_GROUPS.filter((g) => g.label === "Demanda" || g.label === "Producción");
  }
  if (opts.esCalidad) {
    return NAV_GROUPS.filter((g) => g.label === "Calidad" || g.label === "Kardex");
  }
  if (!opts.idempresa) {
    return NAV_GROUPS;
  }
  if (opts.modulosHabilitados === null) {
    return [];
  }
  return NAV_GROUPS.filter((g) => opts.modulosHabilitados!.includes(g.label));
}
