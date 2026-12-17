import type { ReactNode } from "react";

export function PageHeader({ eyebrow, title, subtitle, actions }: { eyebrow?: string; title: string; subtitle?: string; actions?: ReactNode }) {
  return (
    <div className="d-flex align-items-end justify-content-between flex-wrap gap-3 mb-4">
      <div style={{ minWidth: 0 }}>
        {eyebrow ? <span className="label-tecnica d-block mb-2">{eyebrow}</span> : null}
        <h1 className="h2 mb-1">{title}</h1>
        {subtitle ? <p className="text-secondary mb-0">{subtitle}</p> : null}
      </div>
      {actions ? <div className="d-flex flex-wrap gap-2">{actions}</div> : null}
    </div>
  );
}
