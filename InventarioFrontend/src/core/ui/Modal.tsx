import type { ReactNode } from "react";
import { useEffect } from "react";

interface ModalProps {
  open: boolean;
  title: string;
  onClose: () => void;
  children: ReactNode;
  /** "md" (default) es el tamaño angosto de Bootstrap, para formularios
   * cortos; "lg"/"xl" son para contenido denso (ej. el detalle completo de
   * un cliente) y además hacen que solo el body haga scroll, no la página. */
  size?: "md" | "lg" | "xl";
}

const SIZE_CLASS: Record<NonNullable<ModalProps["size"]>, string> = {
  md: "",
  lg: "modal-lg modal-dialog-scrollable",
  xl: "modal-xl modal-dialog-scrollable",
};

export function Modal({ open, title, onClose, children, size = "md" }: ModalProps) {
  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") onClose();
    };
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [open, onClose]);

  if (!open) return null;

  return (
    <>
      <div className="modal-backdrop show" />
      <div
        className="modal d-block"
        tabIndex={-1}
        role="dialog"
        aria-modal="true"
        onMouseDown={(e) => {
          if (e.target === e.currentTarget) onClose();
        }}
      >
        <div className={`modal-dialog modal-dialog-centered ${SIZE_CLASS[size]}`.trim()}>
          <div className="modal-content">
            <div className="modal-header">
              <h2 className="modal-title h5 mb-0">{title}</h2>
              <button type="button" className="btn-close" aria-label="Cerrar" onClick={onClose} />
            </div>
            <div className="modal-body">{children}</div>
          </div>
        </div>
      </div>
    </>
  );
}
