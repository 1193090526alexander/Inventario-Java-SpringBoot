// Tipos compartidos que reflejan los DTOs del backend (InventarioDto). Cada
// feature define además sus propios tipos de request en su carpeta.

export interface PaisDTO {
  idpais: string;
  nombre: string;
}

export interface DepartamentoDTO {
  iddepartamento: string;
  nombre: string;
  pais?: PaisDTO;
}

export interface MunicipioDTO {
  idmunicipio: string;
  nombre: string;
  departamento?: DepartamentoDTO;
}

export interface TipoCultivoDTO {
  idtipocultivo: string;
  tipo: string;
}

export interface ClienteDTO {
  idcliente: string;
  finca: string;
  nit: string;
  contacto: string;
  email: string;
  representantelegal: string;
  correorepresentantelegal: string;
  documentorepresentante: string;
  municipio?: MunicipioDTO;
  direccion: string;
  fechainiciocontrato: string;
  fechainicioproduccion?: string | null;
  tipoCultivo?: TipoCultivoDTO;
  contratovigente: boolean;
  estado: boolean;
  bloqueo_cartera: boolean;
}

export interface SedeDTO {
  idsede: string;
  nombresede: string;
  municipio?: MunicipioDTO;
  direccion: string;
  referenciaespecifica?: string | null;
  nombrecontacto: string;
  telefonocontacto: string;
  correocontacto: string;
  principal: boolean;
  idcliente: string;
}

export interface EspecieDTO {
  idespecie: string;
  nombre: string;
}

export interface CepaDTO {
  idcepa: string;
  especie?: EspecieDTO;
  blancobiologico: string;
  estado: boolean;
}

export interface EstadoPedidoDTO {
  idestadopedido: string;
  nombre: string;
}

export interface DetallePedidoDTO {
  iddetalle?: string;
  cepa: CepaDTO;
  cantidad: number;
  estadoDetallePedido?: EstadoPedidoDTO;
}

export interface PedidoDTO {
  idpedido: string;
  // Nulo cuando el pedido es una reserva interna (sin cliente, a cargo de un
  // empleado vía idempleado) en vez de un pedido de cliente.
  idcliente: string | null;
  idempleado?: string | null;
  fechasolicitud: string;
  sede: SedeDTO | null;
  fechaenvio: string;
  estadoPedido: EstadoPedidoDTO;
  pedidoanticipado: boolean;
  enviosparciales: boolean;
  detalles: DetallePedidoDTO[];
}

export interface UsuarioFincaDTO {
  idcliente: string;
  nombreCompleto: string;
  cedula: string;
  telefono: string;
  correo: string;
  contrasena: string;
}

export interface UsuarioFincaResumenDTO {
  correo: string;
  nombreCompleto: string;
  cedula: string;
  telefono: string;
  activo: boolean;
}

export type RolEmpleado = "USUARIO" | "PRODUCCION" | "CALIDAD";

export interface EmpleadoDTO {
  nombreCompleto: string;
  correo: string;
  contrasena: string;
  rol: RolEmpleado;
}

export interface EmpleadoResumenDTO {
  correo: string;
  nombreCompleto: string;
  rol: string | null;
  activo: boolean;
}

export interface EmpresaDTO {
  idempresa: string;
  nombre: string;
  activo: boolean;
  modulos: string[];
}

export interface RegistroEmpresaDTO {
  nombreEmpresa: string;
  modulos: string[];
  nombreCompletoAdmin: string;
  correoAdmin: string;
  contrasenaAdmin: string;
}

export interface ConfiguracionEmpresaDTO {
  litrosporlote: number;
  nombreempresa: string | null;
  logo: string | null;
  color: string | null;
  correo: string | null;
  telefono: string | null;
  direccion: string | null;
  nit: string | null;
  descripcion: string | null;
}

export interface EstadoProduccionDTO {
  idestadoproduccion: string;
  nombre: string;
}

export interface MetodoProduccionDTO {
  idmetodoproduccion: string;
  nombre: string;
}

export interface EstadoProcesoProduccionDTO {
  id: string;
  convencion: string;
  significado: string;
}

export interface TipoAnalisisDTO {
  idtipoanalisis: string;
  nombre: string;
}

export type ResultadoCalidad = "ACEPTADA" | "RECHAZADA";

export interface CalidadDTO {
  idcalidad: string;
  idop: string;
  lote: string;
  tipoAnalisis: TipoAnalisisDTO;
  esporasml: number;
  ufcml: number;
  dilucion: string;
  ncolonias: number;
  ncoloniasdilucion: number;
  pureza: number;
  observacion: string | null;
  usuarioanalisis: string;
  fecharegistro: string;
  resultado: ResultadoCalidad | null;
  fechaevaluacion: string | null;
}

export interface ProfesionalDTO {
  id: string;
  nombreCompleto: string;
  correo: string;
}

export type TipoKardex = "DISPONIBLE" | "RESERVADO" | "DESPACHADO" | "VENCIDO";

export interface KardexDTO {
  idkardex: string;
  lote: string;
  idop: string;
  cepa: CepaDTO;
  iddetalle?: string | null;
  idpedido?: string | null;
  idcliente?: string | null;
  cantidad: number;
  tipoKardex: TipoKardex;
  fechavencimiento: string;
  fechamaximadespacho?: string | null;
}

export interface DemandaDetalleDTO {
  // Nulos cuando la línea es cantidad "de relleno" sin pedido asociado
  // (solo puede pasar dentro de ProduccionDTO.detalles).
  iddetalle: string | null;
  idpedido: string | null;
  idcliente: string | null;
  cantidad: number;
}

export interface DemandaCepaDTO {
  cepa: CepaDTO;
  cantidadPendiente: number;
  pendientes: DemandaDetalleDTO[];
  disponible: KardexDTO[];
}

export interface ProduccionDTO {
  idop: string;
  // Nulo mientras el estado es SIN_INICIAR: se calcula al pasar a EN_PROCESO.
  lote: string | null;
  cepa: CepaDTO;
  idpedido?: string | null;
  idcliente?: string | null;
  estadoProduccion: EstadoProduccionDTO;
  idprofesional: string;
  fechainicioproceso?: string | null;
  fechafinproceso?: string | null;
  metodoProduccion: MetodoProduccionDTO;
  estadoProcesoProduccion?: EstadoProcesoProduccionDTO | null;
  enviadoACalidad: boolean;
  fechaEnvioCalidad?: string | null;
  fechavencimiento?: string | null;
  detalles: DemandaDetalleDTO[];
  calidades: CalidadDTO[];
}

export type EstadoDespacho =
  | "BORRADOR"
  | "EN_PREPARACION"
  | "EN_VALIDACION"
  | "LISTO_PARA_ENVIAR"
  | "DESPACHADO"
  | "ENTREGADO"
  | "CANCELADO";

export type EstadoDetalleDespacho = "PENDIENTE" | "EMPACANDO" | "EMPACADO" | "VALIDADO" | "DESPACHADO";

export interface DetalleDespachoLoteDTO {
  iddetalledespacholote?: string;
  idkardex: string;
  lote: string;
  idcepa: string;
  cantidadasignada: number;
}

export interface DetalleDespachoDTO {
  iddetalledespacho: string;
  iddetallepedido: string;
  idcepa: string;
  especie: string | null;
  cantidadsolicitada: number;
  cantidadpendiente: number;
  cantidadconfirmada: number;
  estado: EstadoDetalleDespacho;
  observaciones: string | null;
  lotes: DetalleDespachoLoteDTO[];
}

export interface DespachoDTO {
  idespacho: string;
  idpedido: string | null;
  idcliente: string | null;
  nombreCliente: string | null;
  estado: EstadoDespacho;
  fechaestimada: string;
  fechareal: string | null;
  cantidadtotalpendiente: number;
  cantidadtotalconfirmada: number;
  direccion: string | null;
  municipio: string | null;
  referencia: string | null;
  nombreContacto: string | null;
  telefonoContacto: string | null;
  idresponsable: string;
  idvalidador: string | null;
  idempresatransportadora: string | null;
  nombreEmpresaTransportadora: string | null;
  idsedetransportadora: string | null;
  nombreSedeTransportadora: string | null;
  domiciliarionombre: string | null;
  guiaenvio: string | null;
  observaciones: string | null;
  fechacreacion: string;
  creadopor: string;
  detalles: DetalleDespachoDTO[];
}

export interface CrearDespachoDTO {
  fechaestimada: string;
  idresponsable: string;
}

export interface AsignarLoteDTO {
  iddetalledespacho: string;
  idkardex: string;
  cantidadasignada: number;
}

export interface ValidarDespachoDTO {
  aprobado: boolean;
  observaciones?: string;
}

export interface AsignarTransporteDTO {
  idempresatransportadora: string;
  idsedetransportadora: string;
  domiciliarionombre?: string;
  guiaenvio: string;
}

export interface SedeTransportadoraDTO {
  idsedetransportadora?: string;
  idempresatransportadora?: string;
  nombresede: string;
  direccion: string;
  municipio: MunicipioDTO;
  telefono?: string;
  personacontacto?: string;
  activa: boolean;
}

export interface EmpresaTransportadoraDTO {
  idempresatransportadora?: string;
  nombre: string;
  nit: string;
  telefono: string;
  correo?: string;
  activa: boolean;
  sedes: SedeTransportadoraDTO[];
}
