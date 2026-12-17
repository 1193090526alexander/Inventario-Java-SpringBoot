import type { ReactNode } from "react";

type BadgeTone = "success" | "warning" | "danger" | "critical" | "info" | "neutral" | "accent" | "gold";

const TONE_STYLE: Record<BadgeTone, { bg: string; text: string }> = {
  success: { bg: "var(--success-bg)", text: "var(--success-text)" },
  warning: { bg: "var(--warning-bg)", text: "var(--warning-text)" },
  danger: { bg: "var(--danger-bg)", text: "var(--danger-text)" },
  critical: { bg: "var(--critical-bg)", text: "var(--critical-text)" },
  info: { bg: "var(--info-bg)", text: "var(--info-text)" },
  neutral: { bg: "var(--surface-alt)", text: "var(--text-muted)" },
  accent: { bg: "var(--accent-soft)", text: "var(--accent-strong)" },
  gold: { bg: "var(--gold-soft)", text: "var(--gold-strong)" },
};

export function Badge({ tone = "neutral", children }: { tone?: BadgeTone; children: ReactNode }) {
  const { bg, text } = TONE_STYLE[tone];
  // Rectángulo compacto (radio de control), no píldora: en tablas densas se
  // lee como un rótulo de estado, no como un botón.
  return (
    <span
      className="badge fw-semibold d-inline-flex align-items-center gap-1"
      style={{ background: bg, color: text, borderRadius: "var(--radius-sm)" }}
    >
      <span aria-hidden="true" style={{ width: 6, height: 6, borderRadius: "50%", background: text, flex: "none" }} />
      {children}
    </span>
  );
}
