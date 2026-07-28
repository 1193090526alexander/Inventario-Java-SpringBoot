import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { ClienteDTO } from "../../../core/api/types";

export const clientesApi = {
  listar: async (): Promise<ClienteDTO[]> => {
    const response = await apiClient.get<ClienteDTO>("/Api/v1/cliente");
    return response.data;
  },
  registrar: async (cliente: Omit<ClienteDTO, "idcliente">): Promise<string> => {
    const response = await apiClient.post<ClienteDTO>("/Api/v1/cliente", cliente);
    return firstMessage(response);
  },
  actualizar: async (idcliente: string, cliente: ClienteDTO): Promise<string> => {
    const response = await apiClient.put<ClienteDTO>(`/Api/v1/cliente/${idcliente}`, cliente);
    return firstMessage(response);
  },
  cambiarBloqueoCartera: async (idcliente: string, bloqueoCartera: boolean): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/cliente/${idcliente}/bloqueocartera`, { bloqueoCartera });
    return firstMessage(response);
  },
};
