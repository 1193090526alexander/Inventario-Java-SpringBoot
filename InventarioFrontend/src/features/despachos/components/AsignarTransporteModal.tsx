import { Modal } from "../../../core/ui/Modal";
import { SeccionTransporte } from "./DespachoDetalleModal";

interface Props {
  idespacho: string | null;
  onClose: () => void;
  onListo: (mensaje: string) => void;
}

/** Asignar transportadora y despachar directamente desde el ícono de la
 * tabla de despachos, sin tener que abrir el detalle completo. */
export function AsignarTransporteModal({ idespacho, onClose, onListo }: Props) {
  if (!idespacho) return null;
  return (
    <Modal open title={`Asignar transporte — despacho ${idespacho}`} onClose={onClose}>
      <SeccionTransporte
        idespacho={idespacho}
        onListo={(mensaje) => {
          onListo(mensaje);
          onClose();
        }}
      />
    </Modal>
  );
}
