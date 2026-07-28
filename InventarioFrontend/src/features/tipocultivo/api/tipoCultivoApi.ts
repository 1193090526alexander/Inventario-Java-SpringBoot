import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { TipoCultivoDTO } from "../../../core/api/types";

export const tipoCultivoApi = {
  listar: async (): Promise<TipoCultivoDTO[]> => {
    const response = await apiClient.get<TipoCultivoDTO>("/Api/v1/tipocultivo");
    return response.data;
  },
  registrar: async (tipo: string): Promise<string> => {
    const response = await apiClient.post<TipoCultivoDTO>("/Api/v1/tipocultivo", { tipo });
    return firstMessage(response);
  },
};
