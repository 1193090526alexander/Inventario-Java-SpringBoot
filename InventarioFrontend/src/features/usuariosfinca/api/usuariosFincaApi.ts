import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { UsuarioFincaDTO, UsuarioFincaResumenDTO } from "../../../core/api/types";

export const usuariosFincaApi = {
  registrar: async (input: UsuarioFincaDTO): Promise<string> => {
    const response = await apiClient.post<unknown>("/Api/v1/usuariofinca", input);
    return firstMessage(response);
  },
  listarPorCliente: async (idcliente: string): Promise<UsuarioFincaResumenDTO[]> => {
    const response = await apiClient.get<UsuarioFincaResumenDTO>(`/Api/v1/usuariofinca/cliente/${idcliente}`);
    return response.data;
  },
};
