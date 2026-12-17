import { createContext, useCallback, useContext, useRef, useState, type ReactNode } from "react";
import { ApiError } from "../api/apiClient";
import { IconAlertCircle, IconCheckCircle, IconInfoCircle } from "./icons";

type ToastKind = "success" | "error" | "info";

interface Toast {
  id: number;
  kind: ToastKind;
  text: string;
}

interface ToastContextValue {
  notify: (kind: ToastKind, text: string) => void;
  notifySuccess: (text: string) => void;
  notifyError: (error: unknown, fallback?: string) => void;
}

const ToastContext = createContext<ToastContextValue | undefined>(undefined);

const KIND_STYLE: Record<ToastKind, { accent: string; soft: string; label: string; Icon: typeof IconCheckCircle }> = {
  success: { accent: "var(--success-text)", soft: "var(--success-bg)", label: "Listo", Icon: IconCheckCircle },
  error: { accent: "var(--danger-text)", soft: "var(--danger-bg)", label: "Atención", Icon: IconAlertCircle },
  info: { accent: "var(--info-text)", soft: "var(--info-bg)", label: "Información", Icon: IconInfoCircle },
};

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);
  const counter = useRef(0);

  const cerrar = useCallback((id: number) => {
    setToasts((prev) => prev.filter((t) => t.id !== id));
  }, []);

  const notify = useCallback((kind: ToastKind, text: string) => {
    const id = ++counter.current;
    setToasts((prev) => [...prev, { id, kind, text }]);
    window.setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 4200);
  }, []);

  const notifySuccess = useCallback((text: string) => notify("success", text), [notify]);

  const notifyError = useCallback(
    (error: unknown, fallback = "No se pudo procesar la solicitud") => {
      const text = error instanceof ApiError ? error.message : fallback;
      notify("error", text);
    },
    [notify],
  );

  const actual = toasts[0];
  const estilo = actual ? KIND_STYLE[actual.kind] : null;

  return (
    <ToastContext.Provider value={{ notify, notifySuccess, notifyError }}>
      {children}
      {actual && estilo ? (
        <>
          <div className="modal-backdrop show" style={{ zIndex: 1090 }} onClick={() => cerrar(actual.id)} />
          <div
            className="modal d-block"
            role="alertdialog"
            aria-live="assertive"
            style={{ zIndex: 1095 }}
            onMouseDown={(e) => {
              if (e.target === e.currentTarget) cerrar(actual.id);
            }}
          >
            <div className="modal-dialog modal-dialog-centered" style={{ maxWidth: 380 }}>
              <div className="modal-content text-center position-relative" style={{ background: "var(--surface)", padding: "1.75rem 1.5rem 1.5rem" }}>
                <button
                  type="button"
                  className="btn-close position-absolute top-0 end-0 m-3"
                  aria-label="Cerrar"
                  onClick={() => cerrar(actual.id)}
                />
                <div
                  className="d-flex align-items-center justify-content-center mx-auto mb-3"
                  style={{ width: 56, height: 56, borderRadius: "50%", background: estilo.soft, color: estilo.accent }}
                >
                  <estilo.Icon size={28} />
                </div>
                <p
                  className="text-uppercase small fw-bold mb-2"
                  style={{ color: estilo.accent, letterSpacing: "0.08em" }}
                >
                  {estilo.label}
                </p>
                <p className="mb-4" style={{ color: "var(--text)" }}>
                  {actual.text}
                </p>
                <button
                  type="button"
                  className="btn btn-sm mx-auto px-4 fw-semibold border-0"
                  style={{ background: estilo.soft, color: estilo.accent, borderRadius: "var(--radius-sm)" }}
                  onClick={() => cerrar(actual.id)}
                >
                  Cerrar
                </button>
              </div>
            </div>
          </div>
        </>
      ) : null}
    </ToastContext.Provider>
  );
}

export function useToast(): ToastContextValue {
  const ctx = useContext(ToastContext);
  if (!ctx) {
    throw new Error("useToast debe usarse dentro de <ToastProvider>");
  }
  return ctx;
}
