import type { ReactNode } from "react";

export function EmptyState({ title, description, action }: { title: string; description?: string; action?: ReactNode }) {
  return (
    <div className="text-center border-0 rounded-4 bg-white shadow-sm py-5 px-4">
      <div
        className="d-inline-flex align-items-center justify-content-center rounded-circle bg-primary-subtle mb-3"
        style={{ width: 56, height: 56 }}
        aria-hidden="true"
      />
      <p className="fw-semibold mb-1">{title}</p>
      {description ? <p className="text-secondary small mb-0">{description}</p> : null}
      {action ? <div className="mt-3">{action}</div> : null}
    </div>
  );
}
