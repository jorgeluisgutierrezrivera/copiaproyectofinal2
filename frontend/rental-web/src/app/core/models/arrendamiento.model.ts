export type EstadoArrend = 'activo' | 'finalizado' | 'cancelado' | 'en_mora';
export type EstadoCuota = 'pendiente' | 'pagada' | 'en_mora' | 'condonada';
export type TipoInspeccion = 'entrada' | 'salida' | 'rutina';

export interface Arrendamiento {
  id: string;
  clienteId: string;
  inmuebleId: string;
  fechaInicio: string;
  fechaFin: string;
  canonMensual: number;
  estado: EstadoArrend;
  createdAt: string;
}

export interface ArrendamientoDetalle extends Arrendamiento {
  usuarioId?: string;
  depositoPagado?: number;
  diaCobro: number;
  incrementoAnual?: number;
  motivoFin?: string;
  observaciones?: string;
  updatedAt?: string;
}

export interface ArrendamientoRequest {
  clienteId: string;
  inmuebleId: string;
  fechaInicio: string;
  fechaFin: string;
  canonMensual?: number;
  depositoPagado?: number;
  diaCobro?: number;
  incrementoAnual?: number;
  observaciones?: string;
}

export interface Cuota {
  id: string;
  arrendamientoId: string;
  mes: number;
  anio: number;
  fechaVencimiento: string;
  monto: number;
  montoMora: number;
  diasMora: number;
  estado: EstadoCuota;
  pagadaAt?: string;
}

export interface CargoRequest {
  concepto: string;
  monto: number;
  motivo?: string;
}

export interface CargoAdicional {
  id: string;
  arrendamientoId: string;
  concepto: string;
  monto: number;
  motivo?: string;
  createdAt: string;
}

export interface Contrato {
  id: string;
  arrendamientoId: string;
  nroContrato: string;
  firmadoCliente: boolean;
  firmadoAgente: boolean;
  createdAt: string;
}

export interface InspeccionRequest {
  tipo: TipoInspeccion;
  fecha: string;
  descripcion?: string;
  condicionGeneral?: string;
  fotosUrl?: string;
  observaciones?: string;
}

export interface Inspeccion {
  id: string;
  arrendamientoId: string;
  tipo: TipoInspeccion;
  fecha: string;
  descripcion?: string;
  condicionGeneral?: string;
  fotosUrl?: string;
  observaciones?: string;
  realizadoPor?: string;
  createdAt: string;
}
