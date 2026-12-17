import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { PedidoDTO } from "../../../core/api/types";

export interface DetalleInput {
  idcepa: string;
  cantidad: number;
}

export interface RegistrarPedidoInput {
  idcliente: string;
  idsede: string;
  fechaenvio: string;
  pedidoanticipado: boolean;
  enviosparciales: boolean;
  detalles: DetalleInput[];
}

/** Reserva interna: sin cliente ni sede, a cargo de un empleado. Puede tener
 * varias cepas (una por línea, sin repetir); en cada una la cantidad siempre
 * es el litrosporlote de la empresa (el backend la exige exacta, ver
 * PedidoValidator). */
export interface RegistrarReservaInternaInput {
  idempleado: string;
  fechaenvio: string;
  detalles: DetalleInput[];
}

export interface FiltroPedido {
  idcliente?: string;
  idpedido?: string;
  idcepa?: string;
  idespecie?: string;
}

export const pedidosApi = {
  /**
   * Sin filtros trae todos los pedidos que el rol del usuario puede ver:
   * ADMIN/USUARIO ven los de todos los clientes, CLIENTE solo los de su
   * propia finca (el backend lo fuerza aunque se mande otro idcliente).
   */
  listar: async (filtro: FiltroPedido = {}): Promise<PedidoDTO[]> => {
    const params = new URLSearchParams();
    if (filtro.idcliente) params.set("idcliente", filtro.idcliente);
    if (filtro.idpedido) params.set("idpedido", filtro.idpedido);
    if (filtro.idcepa) params.set("idcepa", filtro.idcepa);
    if (filtro.idespecie) params.set("idespecie", filtro.idespecie);
    const query = params.toString();
    const response = await apiClient.get<PedidoDTO>(`/Api/v1/pedido${query ? `?${query}` : ""}`);
    return response.data;
  },
  registrar: async (input: RegistrarPedidoInput): Promise<string> => {
    const response = await apiClient.post<PedidoDTO>("/Api/v1/pedido", {
      idcliente: input.idcliente,
      sede: { idsede: input.idsede },
      fechaenvio: input.fechaenvio,
      pedidoanticipado: input.pedidoanticipado,
      enviosparciales: input.enviosparciales,
      detalles: input.detalles.map((d) => ({ cepa: { idcepa: d.idcepa }, cantidad: d.cantidad })),
    });
    return firstMessage(response);
  },
  registrarReservaInterna: async (input: RegistrarReservaInternaInput): Promise<string> => {
    const response = await apiClient.post<PedidoDTO>("/Api/v1/pedido", {
      idempleado: input.idempleado,
      fechaenvio: input.fechaenvio,
      pedidoanticipado: false,
      enviosparciales: false,
      detalles: input.detalles.map((d) => ({ cepa: { idcepa: d.idcepa }, cantidad: d.cantidad })),
    });
    return firstMessage(response);
  },
  cambiarEstado: async (idpedido: string, nombreEstado: string): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/pedido/${idpedido}/estado`, { nombreEstado });
    return firstMessage(response);
  },
  confirmarRecibido: async (idpedido: string): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/pedido/${idpedido}/confirmar-recibido`, {});
    return firstMessage(response);
  },
};
