export type TipoDocumento = 'ci' | 'pasaporte' | 'ruc' | 'otro';
export type EstadoCliente = 'activo' | 'inactivo' | 'lista_negra';

export interface Cliente {
  id: string;
  nombre: string;
  apellido: string;
  email?: string;
  telefono?: string;
  celular?: string;
  nroDocumento: string;
  tipoDocumento: TipoDocumento;
  ciudad?: string;
  estado: EstadoCliente;
  listaNegra: boolean;
  createdAt: string;
}

export interface ClienteDetalle extends Cliente {
  fechaNacimiento?: string;
  direccion?: string;
  departamento?: string;
  pais?: string;
  referencia?: string;
  motivoListaNegra?: string;
  notasInternas?: string;
  creadoPor?: string;
  updatedAt?: string;
}

export interface ClienteRequest {
  nombre: string;
  apellido: string;
  email?: string;
  telefono?: string;
  celular?: string;
  nroDocumento: string;
  tipoDocumento: TipoDocumento;
  fechaNacimiento?: string;
  direccion?: string;
  ciudad?: string;
  departamento?: string;
  pais?: string;
  referencia?: string;
  notasInternas?: string;
}

export interface DocumentoCliente {
  id: string;
  clienteId: string;
  tipoDoc: TipoDocumento;
  descripcion?: string;
  archivoUrl: string;
  fechaEmision?: string;
  fechaVencimiento?: string;
  verificado: boolean;
  createdAt: string;
}

export interface HistorialEstado {
  id: string;
  estadoAnt?: EstadoCliente;
  estadoNuevo: EstadoCliente;
  motivo?: string;
  cambiadoPor?: string;
  createdAt: string;
}

export interface ListaNegraRequest {
  enLista: boolean;
  motivo?: string;
}
