import type { SVGProps } from "react";

type IconProps = SVGProps<SVGSVGElement> & { size?: number };

function base({ size = 17, ...rest }: IconProps) {
  return {
    width: size,
    height: size,
    viewBox: "0 0 24 24",
    fill: "none",
    stroke: "currentColor",
    strokeWidth: 1.75,
    strokeLinecap: "round" as const,
    strokeLinejoin: "round" as const,
    ...rest,
  };
}

export function IconGrid(props: IconProps) {
  return (
    <svg {...base(props)}>
      <rect x="4" y="4" width="7" height="7" rx="1.2" />
      <rect x="13" y="4" width="7" height="7" rx="1.2" />
      <rect x="4" y="13" width="7" height="7" rx="1.2" />
      <rect x="13" y="13" width="7" height="7" rx="1.2" />
    </svg>
  );
}

export function IconUsersGroup(props: IconProps) {
  return (
    <svg {...base(props)}>
      <circle cx="9" cy="8" r="3" />
      <circle cx="17" cy="9.5" r="2.4" />
      <path d="M3.5 20c0-3.6 2.5-6 5.5-6s5.5 2.4 5.5 6" />
      <path d="M14.5 14.3c2.4 0.2 4.2 2.3 4.2 5.7" />
    </svg>
  );
}

export function IconCart(props: IconProps) {
  return (
    <svg {...base(props)}>
      <circle cx="9" cy="20" r="1.15" />
      <circle cx="17" cy="20" r="1.15" />
      <path d="M3 4h2l2.2 11h9.8L19 8H6.7" />
    </svg>
  );
}

export function IconLeaf(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M5 21c0-9.5 4.2-14 14-14 0 9.5-4.2 14-14 14z" />
      <path d="M5 21c3-3.2 6-6.4 9-11" />
    </svg>
  );
}

export function IconFlask(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M9 3h6" />
      <path d="M10 3v5.5l-5 9A2 2 0 0 0 6.8 21h10.4a2 2 0 0 0 1.8-3.5l-5-9V3" />
      <path d="M8.3 15h7.4" />
    </svg>
  );
}

export function IconBuilding(props: IconProps) {
  return (
    <svg {...base(props)}>
      <rect x="4.5" y="3" width="15" height="18" rx="1.2" />
      <path d="M9 7.5h1M14 7.5h1M9 11.5h1M14 11.5h1M9 15.5h1M14 15.5h1" />
      <path d="M10 21v-3.5h4V21" />
    </svg>
  );
}

export function IconPin(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M12 21s7-7.3 7-12a7 7 0 1 0-14 0c0 4.7 7 12 7 12z" />
      <circle cx="12" cy="9" r="2.4" />
    </svg>
  );
}

export function IconLink(props: IconProps) {
  return (
    <svg {...base(props)}>
      <circle cx="7" cy="12" r="3" />
      <circle cx="17" cy="12" r="3" />
      <path d="M10 12h4" />
    </svg>
  );
}

export function IconUser(props: IconProps) {
  return (
    <svg {...base(props)}>
      <circle cx="12" cy="8" r="3.6" />
      <path d="M5 21c0-4.1 3.1-6.6 7-6.6s7 2.5 7 6.6" />
    </svg>
  );
}

export function IconPlusCircle(props: IconProps) {
  return (
    <svg {...base(props)}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M12 8.2v7.6M8.2 12h7.6" />
    </svg>
  );
}

export function IconClipboardList(props: IconProps) {
  return (
    <svg {...base(props)}>
      <rect x="5" y="4" width="14" height="17" rx="2" />
      <path d="M9 3h6v3H9z" />
      <path d="M8.2 11h7.6M8.2 15h7.6" />
    </svg>
  );
}

export function IconChevron(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M9 6l6 6-6 6" />
    </svg>
  );
}

export function IconDots(props: IconProps) {
  return (
    <svg {...base(props)} fill="currentColor" stroke="none">
      <circle cx="12" cy="5" r="1.8" />
      <circle cx="12" cy="12" r="1.8" />
      <circle cx="12" cy="19" r="1.8" />
    </svg>
  );
}

export function IconPlay(props: IconProps) {
  return (
    <svg {...base(props)} fill="currentColor" stroke="none">
      <path d="M7 4.5v15l13-7.5z" />
    </svg>
  );
}

export function IconMenu(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M4 6h16M4 12h16M4 18h16" />
    </svg>
  );
}

export function IconBell(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M6 10a6 6 0 1 1 12 0c0 4 1.5 5.5 2 6.2H4c0.5-0.7 2-2.2 2-6.2z" />
      <path d="M10 19a2.2 2.2 0 0 0 4 0" />
    </svg>
  );
}

export function IconLayers(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M12 3.5 20.5 8 12 12.5 3.5 8z" />
      <path d="M3.5 12 12 16.5 20.5 12" />
      <path d="M3.5 16 12 20.5 20.5 16" />
    </svg>
  );
}

export function IconCheckCircle(props: IconProps) {
  return (
    <svg {...base(props)}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M8.5 12.3 11 14.8l4.5-5.6" />
    </svg>
  );
}

export function IconColumns(props: IconProps) {
  return (
    <svg {...base(props)}>
      <rect x="3.5" y="4" width="17" height="16" rx="1.5" />
      <path d="M9.5 4v16M14.5 4v16" />
    </svg>
  );
}

export function IconHistory(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M3.5 12a8.5 8.5 0 1 0 2.7-6.2" />
      <path d="M3.5 4.5v4h4" />
      <path d="M12 8v4.5l3 2" />
    </svg>
  );
}

export function IconFacebook(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M14.5 21v-7.2h2.4l0.4-2.8h-2.8v-1.8c0-0.8 0.2-1.35 1.38-1.35H17V5.36C16.73 5.32 15.79 5.24 14.7 5.24c-2.28 0-3.84 1.39-3.84 3.94v2.12H8.5v2.8h2.36V21" />
    </svg>
  );
}

export function IconInstagram(props: IconProps) {
  return (
    <svg {...base(props)}>
      <rect x="3.5" y="3.5" width="17" height="17" rx="4.5" />
      <circle cx="12" cy="12" r="4" />
      <circle cx="17.2" cy="6.8" r="0.9" fill="currentColor" stroke="none" />
    </svg>
  );
}

export function IconWhatsapp(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M6.4 20 7.5 16.4A8 8 0 1 1 10.7 19z" />
      <path d="M8.8 8.7c0.1-0.6 0.6-1 1.1-1s0.7 0 0.9 0.4c0.2 0.4 0.6 1.5 0.7 1.6 0.1 0.15 0.1 0.3 0 0.5-0.1 0.2-0.15 0.3-0.3 0.45-0.15 0.15-0.3 0.35-0.45 0.45-0.15 0.15-0.3 0.3-0.15 0.6 0.15 0.3 0.7 1.2 1.5 1.9 1 0.95 1.9 1.25 2.2 1.4 0.3 0.15 0.45 0.1 0.6-0.1 0.15-0.2 0.65-0.75 0.85-1 0.2-0.25 0.35-0.2 0.6-0.1 0.25 0.1 1.6 0.75 1.9 0.9 0.3 0.15 0.5 0.2 0.55 0.35 0.1 0.15 0.1 0.85-0.2 1.65-0.3 0.8-1.5 1.5-2.1 1.55-0.6 0.1-1.1 0.15-3.6-1-2.9-1.35-4.7-4.4-4.85-4.6-0.15-0.2-1.2-1.6-1.2-3.05 0-1.45 0.75-2.15 1-2.45z" />
    </svg>
  );
}

export function IconInbox(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M4 12h4.2l1.3 2.5h5l1.3-2.5H20" />
      <path d="M4 12 5.6 5.4A1.5 1.5 0 0 1 7 4h10a1.5 1.5 0 0 1 1.4 1.4L20 12v6a1.5 1.5 0 0 1-1.5 1.5h-13A1.5 1.5 0 0 1 4 18z" />
    </svg>
  );
}

export function IconTruck(props: IconProps) {
  return (
    <svg {...base(props)}>
      <rect x="2.5" y="7" width="11" height="9" rx="1" />
      <path d="M13.5 10h3.4l3.1 3.2V16h-6.5" />
      <circle cx="7" cy="17.3" r="1.7" />
      <circle cx="16.5" cy="17.3" r="1.7" />
    </svg>
  );
}

export function IconAlertCircle(props: IconProps) {
  return (
    <svg {...base(props)}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M12 7.8v5" />
      <circle cx="12" cy="16.1" r="0.15" fill="currentColor" stroke="currentColor" strokeWidth="2.2" />
    </svg>
  );
}

export function IconInfoCircle(props: IconProps) {
  return (
    <svg {...base(props)}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M12 11v5" />
      <circle cx="12" cy="7.9" r="0.15" fill="currentColor" stroke="currentColor" strokeWidth="2.2" />
    </svg>
  );
}

/* ---------------------------------------------------------------------
 * Íconos del dominio (laboratorio de bioinsumos). Misma retícula 24px y
 * trazo 1.75 que el resto, más una firma propia: cada uno lleva un único
 * "punto de colonia" relleno (<Colonia />) — la colonia en la placa, la
 * burbuja en el biorreactor, la muestra bajo el microscopio. Va en
 * currentColor, así que en el menú activo toma el color de marca junto
 * con el trazo.
 * ------------------------------------------------------------------- */

function Colonia({ cx, cy, r = 1.6 }: { cx: number; cy: number; r?: number }) {
  return <circle cx={cx} cy={cy} r={r} fill="currentColor" stroke="none" />;
}

/** Cepas: placa de Petri vista desde arriba, con su borde y colonias. */
export function IconPetri(props: IconProps) {
  return (
    <svg {...base(props)}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M6.2 9.4a6.3 6.3 0 0 1 3.2-3.2" opacity="0.55" />
      <Colonia cx={13.6} cy={13.2} r={2} />
      <circle cx="9.2" cy="14.8" r="0.9" />
      <circle cx="15.4" cy="8.9" r="0.9" />
    </svg>
  );
}

/** Especies: bacilo (célula en forma de bastón) con su flagelo. */
export function IconBacilo(props: IconProps) {
  return (
    <svg {...base(props)}>
      <rect x="4.2" y="8.2" width="12" height="7.6" rx="3.8" transform="rotate(-24 10.2 12)" />
      <path d="M16.3 8.1c1.4-.9 2.2-2.4 3.5-2.4" />
      <Colonia cx={9.4} cy={12.4} r={1.5} />
    </svg>
  );
}

/** Producción: biorreactor — tanque con domo, nivel de cultivo y burbuja. */
export function IconBiorreactor(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M12 2.8v2" />
      <path d="M7 8a5 3.2 0 0 1 10 0v9.2a2 2 0 0 1-2 2H9a2 2 0 0 1-2-2Z" />
      <path d="M7 12.6c1.7.9 3.3.9 5 0s3.3-.9 5 0" />
      <path d="M9.5 19.2v2M14.5 19.2v2" />
      <Colonia cx={12.4} cy={16.2} r={1.4} />
    </svg>
  );
}

/** Calidad: microscopio con la muestra en la platina. */
export function IconMicroscopio(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="m9.3 3.6 3.4 2-3.6 6.2-3.4-2Z" />
      <path d="M11 13.4h6M13.5 8.6a5.4 5.4 0 0 1 1.9 9.8" />
      <path d="M5 20.4h14M8.5 20.4v-2.6h5" />
      <Colonia cx={9.4} cy={14.9} r={1.3} />
    </svg>
  );
}

/** Kardex: gradilla con tres viales a distinto nivel (el inventario). */
export function IconViales(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M6.5 4v12.5a1.5 1.5 0 0 0 3 0V4M10.5 4v12.5a1.5 1.5 0 0 0 3 0V4M14.5 4v12.5a1.5 1.5 0 0 0 3 0V4" />
      <path d="M4 4h16M3.5 20.5h17" />
      <path d="M6.5 12h3M14.5 9h3" opacity="0.55" />
      <Colonia cx={12} cy={15.6} r={1.2} />
    </svg>
  );
}

/** Clientes: finca — casa con surcos de cultivo delante. */
export function IconFinca(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M4 11.2 10 6l6 5.2V15H4Z" />
      <path d="M8.4 15v-3h3.2v3" />
      <path d="M2.5 18h19M5 21h14" opacity="0.6" />
      <Colonia cx={18.6} cy={8.4} r={1.6} />
    </svg>
  );
}

/** Pedidos: caja de envío con etiqueta de gota (producto líquido). */
export function IconCajaPedido(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M4 7.6 12 4l8 3.6v8.8L12 20l-8-3.6Z" />
      <path d="M4 7.6 12 11l8-3.4M12 11v9" />
      <Colonia cx={16.2} cy={13.4} r={1.4} />
    </svg>
  );
}

/** Demanda: frasco de cultivo con nivel bajo y flecha de pedido pendiente. */
export function IconDemandaFrasco(props: IconProps) {
  return (
    <svg {...base(props)}>
      <path d="M8.5 3.5h5M9.4 3.5v4.2L5.6 16.4A2.6 2.6 0 0 0 8 20h6a2.6 2.6 0 0 0 2.4-3.6L12.6 7.7V3.5" />
      <path d="M7 14.6h8" opacity="0.55" />
      <path d="M19 12V5.5M16.8 7.7 19 5.5l2.2 2.2" />
      <Colonia cx={10.8} cy={17.2} r={1.3} />
    </svg>
  );
}

/** Despachos: camión cisterna (los bioinsumos viajan en litros). */
export function IconCisterna(props: IconProps) {
  return (
    <svg {...base(props)}>
      <rect x="2.5" y="8" width="11.5" height="7.5" rx="3.75" />
      <path d="M14 10.5h3.6l3 3.2v1.8H14" />
      <circle cx="6.5" cy="17.8" r="1.7" />
      <circle cx="17.2" cy="17.8" r="1.7" />
      <Colonia cx={8.2} cy={11.75} r={1.4} />
    </svg>
  );
}
