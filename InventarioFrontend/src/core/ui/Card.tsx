import type { ReactNode } from "react";

export function Card({ children, className }: { children: ReactNode; className?: string }) {
  return <div className={["card border-0 rounded-4 shadow-sm mb-4", className ?? ""].join(" ").trim()}><div className="card-body p-4">{children}</div></div>;
}

export function CardHeader({ title, subtitle, actions }: { title: ReactNode; subtitle?: ReactNode; actions?: ReactNode }) {
  return (
    <div className="d-flex align-items-start justify-content-between flex-wrap gap-3 mb-3">
      <div>
        <h3 className="h5 mb-1">{title}</h3>
        {subtitle ? <p className="text-secondary small mb-0">{subtitle}</p> : null}
      </div>
      {actions ? <div className="d-flex gap-2">{actions}</div> : null}
    </div>
  );
}
