import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { EmpleadoDTO, EmpleadoResumenDTO } from "../../../core/api/types";

export const empleadosApi = {
  registrar: async (input: EmpleadoDTO): Promise<string> => {
    const response = await apiClient.post<unknown>("/Api/v1/empleado", input);
    return firstMessage(response);
  },
  listar: async (): Promise<EmpleadoResumenDTO[]> => {
    const response = await apiClient.get<EmpleadoResumenDTO>("/Api/v1/empleado");
    return response.data;
  },
};
