export type EstadoVehiculo = 'disponible' | 'en_alquiler' | 'en_mantenimiento' | 'baja';
export type TipoMantenimiento = 'preventivo' | 'correctivo' | 'revision';

export interface CategoriaVehiculo {
  id: string;
  nombre: string;
  descripcion?: string;
  precioDia: number;
  precioSemana?: number;
  precioMes?: number;
  deposito: number;
  kmLibreDia: number;
  costoKmExtra: number;
  pasajerosMax: number;
  activo: boolean;
}

export interface CategoriaRequest {
  nombre: string;
  descripcion?: string;
  precioDia: number;
  deposito?: number;
  kmLibreDia?: number;
  costoKmExtra?: number;
  pasajerosMax?: number;
}

export interface Vehiculo {
  id: string;
  categoriaId: string;
  marca: string;
  modelo: string;
  anio: number;
  placa: string;
  color?: string;
  estado: EstadoVehiculo;
  kilometrajeActual: number;
  imagenPrincipalUrl?: string;
  createdAt: string;
}

export interface VehiculoDetalle extends Vehiculo {
  nroChasis?: string;
  nroMotor?: string;
  tipoCombustible?: string;
  capacidadTanque?: number;
  ubicacionActual?: string;
  notas?: string;
  activo?: boolean;
  updatedAt?: string;
}

export interface VehiculoRequest {
  categoriaId: string;
  marca: string;
  modelo: string;
  anio: number;
  placa: string;
  color?: string;
  nroChasis?: string;
  nroMotor?: string;
  tipoCombustible?: string;
  capacidadTanque?: number;
  imagenPrincipalUrl?: string;
  ubicacionActual?: string;
  notas?: string;
}

export interface ImagenVehiculo {
  id: string;
  vehiculoId: string;
  url: string;
  descripcion?: string;
  orden: number;
}

export interface MantenimientoVehiculo {
  id: string;
  vehiculoId: string;
  tipo: TipoMantenimiento;
  descripcion: string;
  taller?: string;
  fechaEntrada: string;
  fechaSalida?: string;
  kmEntrada?: number;
  costo?: number;
  createdAt: string;
}

export interface MantenimientoRequest {
  tipo: TipoMantenimiento;
  descripcion: string;
  taller?: string;
  fechaEntrada: string;
  kmEntrada?: number;
}
