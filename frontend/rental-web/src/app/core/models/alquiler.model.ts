export type EstadoAlquilerV = 'reservado' | 'activo' | 'completado' | 'cancelado' | 'en_mora';

export interface Alquiler {
  id: string;
  clienteId: string;
  vehiculoId: string;
  fechaInicio: string;
  fechaFinPrevista: string;
  estado: EstadoAlquilerV;
  precioDia: number;
  totalEstimado?: number;
  totalFinal?: number;
  createdAt: string;
}

export interface AlquilerDetalle extends Alquiler {
  usuarioId?: string;
  fechaFinReal?: string;
  depositoCobrado?: number;
  kmSalida: number;
  kmRetorno?: number;
  combustibleSalida?: number;
  combustibleRetorno?: number;
  lugarEntrega?: string;
  lugarDevolucion?: string;
  observaciones?: string;
  updatedAt?: string;
}

export interface ReservaRequest {
  clienteId: string;
  vehiculoId: string;
  fechaInicio: string;
  fechaFinPrevista: string;
  depositoCobrado?: number;
  lugarEntrega?: string;
  observaciones?: string;
}

export interface EntregaRequest {
  kmSalida: number;
  combustibleSalida?: number;
  lugarEntrega?: string;
}

export interface DevolucionRequest {
  kmRetorno: number;
  combustibleRetorno?: number;
  fechaFinReal: string;
  lugarDevolucion?: string;
}

export interface CargoRequest {
  concepto: string;
  monto: number;
  motivo?: string;
}

export interface CargoAdicional {
  id: string;
  alquilerId: string;
  concepto: string;
  monto: number;
  motivo?: string;
  createdAt: string;
}

export interface Contrato {
  id: string;
  alquilerId: string;
  nroContrato: string;
  firmadoCliente: boolean;
  firmadoAgente: boolean;
  createdAt: string;
}
