import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { MetodoProduccionDTO } from "../../../core/api/types";

export const metodoProduccionApi = {
  listar: async (): Promise<MetodoProduccionDTO[]> => {
    const response = await apiClient.get<MetodoProduccionDTO>("/Api/v1/metodoproduccion");
    return response.data;
  },
  registrar: async (nombre: string): Promise<string> => {
    const response = await apiClient.post<MetodoProduccionDTO>("/Api/v1/metodoproduccion", { nombre });
    return firstMessage(response);
  },
};
