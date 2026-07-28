import { apiClient } from "../../../core/api/apiClient";
import type { MunicipioDTO } from "../../../core/api/types";

export const municipiosApi = {
  listar: async (): Promise<MunicipioDTO[]> => {
    const response = await apiClient.get<MunicipioDTO>("/Api/v1/municipio");
    return response.data;
  },
};
