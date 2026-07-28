import { apiClient } from "../../../core/api/apiClient";
import type { ProfesionalDTO } from "../../../core/api/types";

export const profesionalApi = {
  listar: async (): Promise<ProfesionalDTO[]> => {
    const response = await apiClient.get<ProfesionalDTO>("/Api/v1/profesional");
    return response.data;
  },
};
