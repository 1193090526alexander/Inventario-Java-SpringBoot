import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { TipoAnalisisDTO } from "../../../core/api/types";

export const tipoAnalisisApi = {
  listar: async (): Promise<TipoAnalisisDTO[]> => {
    const response = await apiClient.get<TipoAnalisisDTO>("/Api/v1/tipoanalisis");
    return response.data;
  },
  registrar: async (nombre: string): Promise<string> => {
    const response = await apiClient.post<TipoAnalisisDTO>("/Api/v1/tipoanalisis", { nombre });
    return firstMessage(response);
  },
};
