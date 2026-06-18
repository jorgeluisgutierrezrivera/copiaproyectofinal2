export type CanalNotif = 'email' | 'sms' | 'in_app' | 'whatsapp';
export type EstadoNotif = 'pendiente' | 'enviado' | 'fallido';

export interface Notificacion {
  id: string;
  clienteId: string;
  canal: CanalNotif;
  tipoOrigen?: string;
  referenciaId?: string;
  asunto?: string;
  mensaje: string;
  estado: EstadoNotif;
  intentos: number;
  enviadoAt?: string;
  errorDetalle?: string;
  createdAt: string;
}

export interface NotificacionRequest {
  clienteId: string;
  canal: CanalNotif;
  asunto?: string;
  mensaje: string;
  tipoOrigen?: string;
  referenciaId?: string;
}

export interface RecordatorioRequest {
  arrendamientoId: string;
  clienteId: string;
  canal?: CanalNotif;
}
