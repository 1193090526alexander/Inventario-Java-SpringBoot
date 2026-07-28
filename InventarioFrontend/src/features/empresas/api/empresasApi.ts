import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { EmpresaDTO, RegistroEmpresaDTO } from "../../../core/api/types";

export const empresasApi = {
  listar: async (): Promise<EmpresaDTO[]> => {
    const response = await apiClient.get<EmpresaDTO>("/Api/v1/empresa");
    return response.data;
  },
  registrar: async (input: RegistroEmpresaDTO): Promise<string> => {
    const response = await apiClient.post<unknown>("/Api/v1/empresa", input);
    return firstMessage(response);
  },
  actualizarModulos: async (idempresa: string, modulos: string[]): Promise<string> => {
    const response = await apiClient.put<unknown>(`/Api/v1/empresa/${idempresa}/modulos`, { modulos });
    return firstMessage(response);
  },
  cambiarEstado: async (idempresa: string, activo: boolean): Promise<string> => {
    const response = await apiClient.put<unknown>(`/Api/v1/empresa/${idempresa}/estado`, { activo });
    return firstMessage(response);
  },
  consultarMisModulos: async (): Promise<string[]> => {
    const response = await apiClient.get<string>("/Api/v1/empresa/mis-modulos");
    return response.data;
  },
};
