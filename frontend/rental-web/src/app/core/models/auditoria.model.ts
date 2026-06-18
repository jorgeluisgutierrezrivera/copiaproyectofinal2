export interface Auditoria {
  id: string;
  usuarioId?: string;
  tabla: string;
  registroId: string;
  accion: string;
  datosAnt?: Record<string, unknown>;
  datosNuevo?: Record<string, unknown>;
  ipAddress?: string;
  createdAt: string;
}
