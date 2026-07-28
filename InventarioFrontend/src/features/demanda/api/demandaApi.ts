import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { DemandaCepaDTO } from "../../../core/api/types";

export interface ItemReservaInput {
  idkardex: string;
  iddetalle: string;
  cantidad: number;
}

export interface ItemProduccionInput {
  iddetalle?: string | null;
  cantidad: number;
}

export interface CrearProduccionInput {
  idcepa: string;
  items: ItemProduccionInput[];
  idprofesional: string;
}

export const demandaApi = {
  consultar: async (): Promise<DemandaCepaDTO[]> => {
    const response = await apiClient.get<DemandaCepaDTO>("/Api/v1/demanda");
    return response.data;
  },
  reservar: async (items: ItemReservaInput[]): Promise<string> => {
    const response = await apiClient.post<unknown>("/Api/v1/demanda/reservar", { items });
    return firstMessage(response);
  },
  crearProduccion: async (input: CrearProduccionInput): Promise<string> => {
    const response = await apiClient.post<unknown>("/Api/v1/demanda/produccion", input);
    return firstMessage(response);
  },
};
