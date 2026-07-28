import type { ReactNode } from "react";

export function PageHeader({ eyebrow, title, subtitle, actions }: { eyebrow?: string; title: string; subtitle?: string; actions?: ReactNode }) {
  return (
    <div className="d-flex align-items-start justify-content-between flex-wrap gap-3 mb-4">
      <div>
        {eyebrow ? (
          <span className="d-inline-flex align-items-center gap-2 text-uppercase small fw-semibold text-primary mb-1" style={{ letterSpacing: "0.06em" }}>
            <span aria-hidden="true" style={{ display: "inline-block", width: 14, height: 2, background: "currentColor" }} />
            {eyebrow}
          </span>
        ) : null}
        <h1 className="h2 mb-1">{title}</h1>
        {subtitle ? <p className="text-secondary mb-0">{subtitle}</p> : null}
      </div>
      {actions ? <div className="d-flex gap-2">{actions}</div> : null}
    </div>
  );
}
