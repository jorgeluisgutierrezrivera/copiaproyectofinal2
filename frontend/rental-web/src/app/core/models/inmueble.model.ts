export type EstadoInmueble = 'disponible' | 'arrendado' | 'en_mantenimiento' | 'baja';

export interface TipoInmueble {
  id: string;
  nombre: string;
  descripcion?: string;
  activo: boolean;
}

export interface TipoRequest {
  nombre: string;
  descripcion?: string;
}

export interface Inmueble {
  id: string;
  tipoId: string;
  nombre: string;
  ciudad: string;
  direccion: string;
  habitaciones: number;
  banos: number;
  precioMes: number;
  estado: EstadoInmueble;
  imagenPrincipalUrl?: string;
  createdAt: string;
}

export interface InmuebleDetalle extends Inmueble {
  descripcion?: string;
  departamento?: string;
  pais?: string;
  latitud?: number;
  longitud?: number;
  areaM2?: number;
  mediosBanos?: number;
  parqueos?: number;
  pisos?: number;
  amoblado?: boolean;
  depositoGarantia?: number;
  mesesDeposito?: number;
  notasInternas?: string;
  propietarioNombre?: string;
  propietarioContacto?: string;
  activo?: boolean;
  updatedAt?: string;
}

export interface InmuebleRequest {
  tipoId: string;
  nombre: string;
  descripcion?: string;
  direccion: string;
  ciudad: string;
  departamento?: string;
  pais?: string;
  areaM2?: number;
  habitaciones?: number;
  banos?: number;
  mediosBanos?: number;
  parqueos?: number;
  pisos?: number;
  amoblado?: boolean;
  precioMes: number;
  depositoGarantia?: number;
  mesesDeposito?: number;
  imagenPrincipalUrl?: string;
  notasInternas?: string;
  propietarioNombre?: string;
  propietarioContacto?: string;
}

export interface ImagenInmueble {
  id: string;
  inmuebleId: string;
  url: string;
  descripcion?: string;
  orden: number;
}

export interface CaracteristicaInmueble {
  id: string;
  inmuebleId: string;
  caracteristica: string;
}

export interface MantenimientoInmueble {
  id: string;
  inmuebleId: string;
  descripcion: string;
  tipo?: string;
  fechaSolicitud: string;
  fechaEjecucion?: string;
  proveedor?: string;
  costo?: number;
  createdAt: string;
}

export interface MantenimientoRequest {
  descripcion: string;
  tipo?: string;
  fechaSolicitud: string;
  proveedor?: string;
}
