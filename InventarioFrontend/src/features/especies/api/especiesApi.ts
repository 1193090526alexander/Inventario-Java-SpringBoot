import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { EspecieDTO } from "../../../core/api/types";

export const especiesApi = {
  listar: async (): Promise<EspecieDTO[]> => {
    const response = await apiClient.get<EspecieDTO>("/Api/v1/especie");
    return response.data;
  },
  registrar: async (nombre: string): Promise<string> => {
    const response = await apiClient.post<EspecieDTO>("/Api/v1/especie", { nombre });
    return firstMessage(response);
  },
};
