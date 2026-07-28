import { apiClient } from "../../../core/api/apiClient";
import type { EstadoPedidoDTO } from "../../../core/api/types";

export const estadoPedidoApi = {
  listar: async (): Promise<EstadoPedidoDTO[]> => {
    const response = await apiClient.get<EstadoPedidoDTO>("/Api/v1/estadopedido");
    return response.data;
  },
};
