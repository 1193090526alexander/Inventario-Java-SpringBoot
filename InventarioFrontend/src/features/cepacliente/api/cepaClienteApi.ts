import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { CepaDTO } from "../../../core/api/types";

export const cepaClienteApi = {
  listarPorCliente: async (idcliente: string): Promise<CepaDTO[]> => {
    const response = await apiClient.get<CepaDTO>(`/Api/v1/cepacliente/cliente/${idcliente}`);
    return response.data;
  },
  asignar: async (idcliente: string, idcepas: string[]): Promise<string> => {
    const response = await apiClient.post<unknown>(`/Api/v1/cepacliente/cliente/${idcliente}`, { idcepas });
    return firstMessage(response);
  },
};
