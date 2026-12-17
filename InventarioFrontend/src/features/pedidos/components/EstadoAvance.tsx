import { EstadoBadge } from "./EstadoBadge";

/** Ciclo de vida de una línea de pedido (detallepedido.idestadodetallepedido,
 * ver V31/V32): cada línea avanza por estos estados en orden. CANCELADO no
 * está en la secuencia — se muestra con la pista vacía y el nombre en rojo. */
const CICLO_LINEA = ["PENDIENTE", "EN_PRODUCCION", "EN_CALIDAD", "DISPONIBLE", "EN_DESPACHO", "ENVIADO", "ENTREGADO"];

/** Muestra en qué punto del ciclo va una línea de pedido: segmentos ya
 * recorridos, el actual resaltado con el color de marca y los que faltan
 * como hueco. Estilos en bootstrap-overrides.css (.estado-avance*). */
export function EstadoAvance({ nombre }: { nombre: string }) {
  const cancelado = nombre === "CANCELADO";
  const indice = CICLO_LINEA.indexOf(nombre);

  // Un estado fuera del ciclo (p. ej. uno que se agregue después) no se puede
  // ubicar en la pista: se cae al badge de siempre en vez de mentir.
  if (!cancelado && indice === -1) return <EstadoBadge nombre={nombre} />;

  const etiqueta = nombre.replace(/_/g, " ");
  return (
    <span
      className={["estado-avance", cancelado ? "cancelado" : ""].join(" ").trim()}
      title={cancelado ? "Línea cancelada" : `Paso ${indice + 1} de ${CICLO_LINEA.length}: ${etiqueta}`}
    >
      <span className="estado-avance-pista" aria-hidden="true">
        {CICLO_LINEA.map((paso, i) => (
          <span key={paso} className={cancelado ? "" : i < indice ? "hecho" : i === indice ? "actual" : ""} />
        ))}
      </span>
      <span className="estado-avance-nombre">{etiqueta}</span>
    </span>
  );
}
