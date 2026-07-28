import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { EmpresaTransportadoraDTO, SedeTransportadoraDTO } from "../../../core/api/types";

export const transportadorasApi = {
  listar: async (): Promise<EmpresaTransportadoraDTO[]> => {
    const response = await apiClient.get<EmpresaTransportadoraDTO>("/Api/v1/empresatransportadora");
    return response.data;
  },
  registrar: async (input: EmpresaTransportadoraDTO): Promise<string> => {
    const response = await apiClient.post<unknown>("/Api/v1/empresatransportadora", input);
    return firstMessage(response);
  },
  listarSedes: async (idempresatransportadora: string): Promise<SedeTransportadoraDTO[]> => {
    const response = await apiClient.get<SedeTransportadoraDTO>(`/Api/v1/empresatransportadora/${idempresatransportadora}/sede`);
    return response.data;
  },
  registrarSede: async (idempresatransportadora: string, input: SedeTransportadoraDTO): Promise<string> => {
    const response = await apiClient.post<unknown>(`/Api/v1/empresatransportadora/${idempresatransportadora}/sede`, input);
    return firstMessage(response);
  },
};
