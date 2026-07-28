import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type { ProduccionDTO, ResultadoCalidad } from "../../../core/api/types";

export interface RegistrarAnalisisCalidadInput {
  idtipoanalisis: string;
  esporasml: number;
  ufcml: number;
  dilucion: string;
  ncolonias: number;
  ncoloniasdilucion: number;
  pureza: number;
  observacion?: string;
}

export const produccionApi = {
  listar: async (): Promise<ProduccionDTO[]> => {
    const response = await apiClient.get<ProduccionDTO>("/Api/v1/produccion");
    return response.data;
  },
  cambiarEstado: async (
    idop: string,
    nombreEstado: string,
    opciones: { fechavencimiento?: string; idestadoprocesoproduccion?: string; idmetodoproduccion?: string } = {},
  ): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/produccion/${idop}/estado`, {
      nombreEstado,
      ...(opciones.fechavencimiento ? { fechavencimiento: opciones.fechavencimiento } : {}),
      ...(opciones.idestadoprocesoproduccion ? { idestadoprocesoproduccion: opciones.idestadoprocesoproduccion } : {}),
      ...(opciones.idmetodoproduccion ? { idmetodoproduccion: opciones.idmetodoproduccion } : {}),
    });
    return firstMessage(response);
  },
  enviarACalidad: async (idop: string): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/produccion/${idop}/calidad`, {});
    return firstMessage(response);
  },
  registrarAnalisisCalidad: async (idop: string, input: RegistrarAnalisisCalidadInput): Promise<string> => {
    const response = await apiClient.post<unknown>(`/Api/v1/produccion/${idop}/calidad/analisis`, input);
    return firstMessage(response);
  },
  evaluarCalidad: async (idop: string, resultado: ResultadoCalidad, fechavencimiento?: string): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/produccion/${idop}/calidad/evaluar`, {
      resultado,
      ...(fechavencimiento ? { fechavencimiento } : {}),
    });
    return firstMessage(response);
  },
};
