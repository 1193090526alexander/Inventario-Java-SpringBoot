import { Badge } from "../../../core/ui/Badge";
import type { EstadoDespacho } from "../../../core/api/types";

const TONE_BY_ESTADO: Record<EstadoDespacho, "warning" | "accent" | "info" | "gold" | "success" | "critical" | "neutral"> = {
  BORRADOR: "neutral",
  EN_PREPARACION: "warning",
  EN_VALIDACION: "accent",
  LISTO_PARA_ENVIAR: "gold",
  DESPACHADO: "info",
  ENTREGADO: "success",
  CANCELADO: "critical",
};

const LABEL_BY_ESTADO: Record<EstadoDespacho, string> = {
  BORRADOR: "Borrador",
  EN_PREPARACION: "En preparación",
  EN_VALIDACION: "En validación",
  LISTO_PARA_ENVIAR: "Listo para enviar",
  DESPACHADO: "Despachado",
  ENTREGADO: "Entregado",
  CANCELADO: "Cancelado",
};

export function EstadoDespachoBadge({ estado }: { estado: EstadoDespacho }) {
  return <Badge tone={TONE_BY_ESTADO[estado]}>{LABEL_BY_ESTADO[estado]}</Badge>;
}
