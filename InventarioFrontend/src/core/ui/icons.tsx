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
