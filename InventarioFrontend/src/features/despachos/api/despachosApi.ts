import { apiClient, firstMessage } from "../../../core/api/apiClient";
import type {
  AsignarLoteDTO,
  AsignarTransporteDTO,
  DespachoDTO,
  DetalleDespachoLoteDTO,
  CrearDespachoDTO,
  PedidoDTO,
  ValidarDespachoDTO,
} from "../../../core/api/types";

export const despachosApi = {
  listar: async (): Promise<DespachoDTO[]> => {
    const response = await apiClient.get<DespachoDTO>("/Api/v1/despacho");
    return response.data;
  },
  consultar: async (idespacho: string): Promise<DespachoDTO> => {
    const response = await apiClient.get<DespachoDTO>(`/Api/v1/despacho/${idespacho}`);
    return response.data[0];
  },
  crear: async (input: CrearDespachoDTO): Promise<string> => {
    const response = await apiClient.post<unknown>("/Api/v1/despacho", input);
    return firstMessage(response);
  },
  pedidosDespachables: async (): Promise<PedidoDTO[]> => {
    const response = await apiClient.get<PedidoDTO>("/Api/v1/despacho/pedidos-despachables");
    return response.data;
  },
  asignarPedido: async (idespacho: string, idpedido: string): Promise<string> => {
    const response = await apiClient.post<unknown>(`/Api/v1/despacho/${idespacho}/pedido`, { idpedido });
    return firstMessage(response);
  },
  lotesDisponibles: async (iddetalledespacho: string): Promise<DetalleDespachoLoteDTO[]> => {
    const response = await apiClient.get<DetalleDespachoLoteDTO>(`/Api/v1/despacho/detalle/${iddetalledespacho}/lotes-disponibles`);
    return response.data;
  },
  asignarLote: async (idespacho: string, input: AsignarLoteDTO): Promise<string> => {
    const response = await apiClient.post<unknown>(`/Api/v1/despacho/${idespacho}/lote`, input);
    return firstMessage(response);
  },
  marcarEmpacado: async (iddetalledespacho: string, empacado: boolean): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/despacho/detalle/${iddetalledespacho}/empacado`, { empacado });
    return firstMessage(response);
  },
  validar: async (idespacho: string, input: ValidarDespachoDTO): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/despacho/${idespacho}/validar`, input);
    return firstMessage(response);
  },
  asignarTransporte: async (idespacho: string, input: AsignarTransporteDTO): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/despacho/${idespacho}/transporte`, input);
    return firstMessage(response);
  },
  cancelar: async (idespacho: string, observaciones?: string): Promise<string> => {
    const response = await apiClient.patch<unknown>(`/Api/v1/despacho/${idespacho}/cancelar`, { observaciones });
    return firstMessage(response);
  },
};
