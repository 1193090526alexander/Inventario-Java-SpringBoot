import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { CepaDTO } from "../../../core/api/types";

export const cepasApi = {
  listar: async (): Promise<CepaDTO[]> => {
    const response = await apiClient.get<CepaDTO>("/Api/v1/cepa");
    return response.data;
  },
  registrar: async (idespecie: string, blancobiologico: string): Promise<string> => {
    const response = await apiClient.post<CepaDTO>("/Api/v1/cepa", {
      especie: { idespecie },
      blancobiologico,
    });
    return firstMessage(response);
  },
  cambiarEstado: async (idcepa: string, estado: boolean): Promise<string> => {
    const response = await apiClient.patch<CepaDTO>(`/Api/v1/cepa/${idcepa}/estado`, { estado });
    return firstMessage(response);
  },
};
