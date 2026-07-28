import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { ConfiguracionEmpresaDTO } from "../../../core/api/types";

export const configuracionEmpresaApi = {
  consultar: async (): Promise<ConfiguracionEmpresaDTO> => {
    const response = await apiClient.get<ConfiguracionEmpresaDTO>("/Api/v1/configuracionempresa");
    return response.data[0];
  },
  actualizar: async (config: ConfiguracionEmpresaDTO): Promise<string> => {
    const response = await apiClient.put<ConfiguracionEmpresaDTO>("/Api/v1/configuracionempresa", config);
    return firstMessage(response);
  },
};
