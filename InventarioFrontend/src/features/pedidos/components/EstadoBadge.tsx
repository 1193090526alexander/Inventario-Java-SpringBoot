import { Badge } from "../../../core/ui/Badge";

const TONE_BY_ESTADO: Record<string, "warning" | "accent" | "success" | "critical" | "gold" | "info"> = {
  PENDIENTE: "warning",
  EN_PROCESO: "accent",
  EN_PRODUCCION: "gold",
  EN_CALIDAD: "accent",
  DISPONIBLE: "gold",
  EN_DESPACHO: "info",
  ENVIADO: "info",
  ENTREGADO: "success",
  CANCELADO: "critical",
};

export function EstadoBadge({ nombre }: { nombre: string }) {
  return <Badge tone={TONE_BY_ESTADO[nombre] ?? "neutral"}>{nombre.replace("_", " ")}</Badge>;
}
