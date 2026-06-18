export type TipoOrigenPago = 'alquiler_vehiculo' | 'arrendamiento_inmueble';
export type TipoPago = 'anticipo' | 'saldo' | 'deposito' | 'cuota' | 'cargo_extra' | 'devolucion';
export type MetodoPago = 'efectivo' | 'transferencia' | 'tarjeta' | 'qr' | 'otro';
export type EstadoPago = 'pendiente' | 'procesado' | 'fallido' | 'reembolsado';

export interface Pago {
  id: string;
  clienteId: string;
  tipoOrigen: TipoOrigenPago;
  referenciaId: string;
  tipoPago: TipoPago;
  metodoPago: MetodoPago;
  monto: number;
  estado: EstadoPago;
  pagadoAt?: string;
  createdAt: string;
}

export interface PagoDetalle extends Pago {
  referenciaExterna?: string;
  notas?: string;
  registradoPor?: string;
}

export interface PagoRequest {
  clienteId: string;
  tipoOrigen: TipoOrigenPago;
  referenciaId: string;
  tipoPago: TipoPago;
  metodoPago: MetodoPago;
  monto: number;
  referenciaExterna?: string;
  notas?: string;
}

export interface Recibo {
  id: string;
  pagoId: string;
  nroRecibo: string;
  pdfUrl?: string;
  emitidoPor?: string;
  emitidoAt: string;
}
