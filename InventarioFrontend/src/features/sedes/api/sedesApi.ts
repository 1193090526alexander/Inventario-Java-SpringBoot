import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { SedeDTO } from "../../../core/api/types";

export interface RegistrarSedeInput {
  nombresede: string;
  idmunicipio: string;
  direccion: string;
  referenciaespecifica?: string;
  nombrecontacto: string;
  telefonocontacto: string;
  correocontacto: string;
  idcliente: string;
}

export const sedesApi = {
  listarPorCliente: async (idcliente: string): Promise<SedeDTO[]> => {
    const response = await apiClient.get<SedeDTO>(`/Api/v1/sede/cliente/${idcliente}`);
    return response.data;
  },
  registrar: async (input: RegistrarSedeInput): Promise<string> => {
    const response = await apiClient.post<SedeDTO>("/Api/v1/sede", {
      nombresede: input.nombresede,
      municipio: { idmunicipio: input.idmunicipio },
      direccion: input.direccion,
      referenciaespecifica: input.referenciaespecifica || null,
      nombrecontacto: input.nombrecontacto,
      telefonocontacto: input.telefonocontacto,
      correocontacto: input.correocontacto,
      idcliente: input.idcliente,
    });
    return firstMessage(response);
  },
};
