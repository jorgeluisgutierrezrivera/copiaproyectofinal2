export interface RolResumen {
  id: string;
  nombre: string;
}

export interface Usuario {
  id: string;
  keycloakSub: string;
  nombre: string;
  apellido: string;
  email: string;
  telefono?: string;
  activo: boolean;
  rol: RolResumen;
  permisos: string[];
  ultimoAcceso?: string;
}

export interface Rol {
  id: string;
  nombre: string;
  descripcion?: string;
  permisos: string[];
}

export interface UsuarioUpdate {
  nombre?: string;
  apellido?: string;
  telefono?: string;
  rolId?: string;
  activo?: boolean;
}
