export interface Configuracion {
  id: string;
  clave: string;
  valor: string;
  descripcion?: string;
  updatedAt: string;
}

export interface ConfiguracionUpdate {
  valor: string;
  descripcion?: string;
}

/** Envelope de paginación estándar del backend. */
export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}
