import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { EstadoProcesoProduccionDTO } from "../../../core/api/types";

export const estadoProcesoProduccionApi = {
  listar: async (): Promise<EstadoProcesoProduccionDTO[]> => {
    const response = await apiClient.get<EstadoProcesoProduccionDTO>("/Api/v1/estadoprocesoproduccion");
    return response.data;
  },
  registrar: async (convencion: string, significado: string): Promise<string> => {
    const response = await apiClient.post<EstadoProcesoProduccionDTO>("/Api/v1/estadoprocesoproduccion", {
      convencion,
      significado,
    });
    return firstMessage(response);
  },
};
