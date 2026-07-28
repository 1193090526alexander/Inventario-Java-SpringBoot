import { useEffect, useRef, useState, type ReactNode } from "react";
import { createPortal } from "react-dom";
import { IconDots } from "./icons";

export interface RowActionItem {
  key: string;
  label: string;
  icon?: ReactNode;
  onClick: () => void;
}

interface RowActionsMenuProps {
  items: RowActionItem[];
  ariaLabel?: string;
  /** Muestra un spinner en vez del ícono y deshabilita el botón (ej. mientras
   * se aplica la acción elegida). */
  busy?: boolean;
}

/**
 * Botón de "más opciones" (ícono de puntos) que abre un menú de acciones por
 * fila de tabla. El menú se renderiza con un portal a document.body en vez
 * de quedar anidado dentro de la fila: `Table.tsx` envuelve las tablas en un
 * `.table-card` con `overflow: hidden` (para las esquinas redondeadas) y
 * antes de este componente el menú era `position: absolute` DENTRO de esa
 * misma fila, así que cualquier fila cerca del borde de la tabla lo
 * recortaba y quedaba invisible/"detrás" de la tabla. Con el portal, el
 * menú es `position: fixed` posicionado desde el rect del botón y ya no
 * depende del overflow de ningún ancestro.
 */
export function RowActionsMenu({ items, ariaLabel = "Más opciones", busy = false }: RowActionsMenuProps) {
  const [abierto, setAbierto] = useState(false);
  const [posicion, setPosicion] = useState<{ top: number; right: number } | null>(null);
  const botonRef = useRef<HTMLButtonElement>(null);
  const menuRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!abierto) return;

    function actualizarPosicion() {
      const rect = botonRef.current?.getBoundingClientRect();
      if (!rect) return;
      setPosicion({ top: rect.bottom + 4, right: window.innerWidth - rect.right });
    }

    actualizarPosicion();

    function onClickFuera(e: MouseEvent) {
      const objetivo = e.target as Node;
      if (botonRef.current?.contains(objetivo) || menuRef.current?.contains(objetivo)) return;
      setAbierto(false);
    }
    // Un contenedor con scroll (la tabla, la página) puede desalinear la
    // posición calculada — más simple y predecible cerrar el menú que
    // intentar re-anclarlo en cada evento de scroll.
    function cerrar() {
      setAbierto(false);
    }

    document.addEventListener("mousedown", onClickFuera);
    window.addEventListener("scroll", cerrar, true);
    window.addEventListener("resize", cerrar);
    return () => {
      document.removeEventListener("mousedown", onClickFuera);
      window.removeEventListener("scroll", cerrar, true);
      window.removeEventListener("resize", cerrar);
    };
  }, [abierto]);

  if (items.length === 0) {
    return null;
  }

  return (
    <>
      <button
        ref={botonRef}
        type="button"
        className="btn btn-sm btn-link text-body p-1"
        aria-label={ariaLabel}
        aria-expanded={abierto}
        disabled={busy}
        onClick={() => setAbierto((v) => !v)}
      >
        {busy ? <span className="spinner-border spinner-border-sm" aria-hidden="true" /> : <IconDots size={16} />}
      </button>
      {abierto && posicion
        ? createPortal(
            <div
              ref={menuRef}
              className="bg-body border rounded-3 shadow-sm py-1"
              style={{ position: "fixed", top: posicion.top, right: posicion.right, zIndex: 1040, minWidth: 190 }}
            >
              {items.map((item) => (
                <button
                  key={item.key}
                  type="button"
                  className="btn btn-link text-body text-decoration-none d-flex align-items-center gap-2 w-100 text-start px-3 py-2"
                  onClick={() => {
                    setAbierto(false);
                    item.onClick();
                  }}
                >
                  {item.icon}
                  <span>{item.label}</span>
                </button>
              ))}
            </div>,
            document.body,
          )
        : null}
    </>
  );
}
