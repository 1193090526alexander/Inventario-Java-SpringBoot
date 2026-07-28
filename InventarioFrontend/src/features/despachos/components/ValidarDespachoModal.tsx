import { Modal } from "../../../core/ui/Modal";
import { SeccionValidar } from "./DespachoDetalleModal";
import type { DespachoDTO } from "../../../core/api/types";

interface Props {
  despacho: DespachoDTO | null;
  usuarioActual: string | null;
  onClose: () => void;
  onListo: (mensaje: string) => void;
}

/** Validar directamente desde el ícono de la tabla de despachos, sin tener
 * que abrir el detalle completo — el mismo formulario que ya vivía dentro de
 * DespachoDetalleModal, solo que ahora también se puede llegar a él en un
 * paso desde la lista. */
export function ValidarDespachoModal({ despacho, usuarioActual, onClose, onListo }: Props) {
  if (!despacho) return null;
  return (
    <Modal open title={`Validar despacho ${despacho.idespacho}`} onClose={onClose}>
      <SeccionValidar
        idespacho={despacho.idespacho}
        responsable={despacho.idresponsable}
        usuarioActual={usuarioActual}
        onListo={(mensaje) => {
          onListo(mensaje);
          onClose();
        }}
      />
    </Modal>
  );
}
