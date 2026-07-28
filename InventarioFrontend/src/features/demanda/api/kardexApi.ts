import { apiClient } from "../../../core/api/apiClient";
import type { KardexDTO } from "../../../core/api/types";

export const kardexApi = {
  listar: async (): Promise<KardexDTO[]> => {
    const response = await apiClient.get<KardexDTO>("/Api/v1/kardex");
    return response.data;
  },
};
