import { apiClient } from "../../../core/api/apiClient";
import type { DepartamentoDTO } from "../../../core/api/types";

export const departamentosApi = {
  listar: async (): Promise<DepartamentoDTO[]> => {
    const response = await apiClient.get<DepartamentoDTO>("/Api/v1/departamento");
    return response.data;
  },
};
