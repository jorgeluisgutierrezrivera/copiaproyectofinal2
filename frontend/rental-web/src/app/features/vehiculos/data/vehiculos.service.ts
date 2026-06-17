import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PageResponse } from '../../../core/models/configuracion.model';
import {
  CategoriaRequest,
  CategoriaVehiculo,
  EstadoVehiculo,
  ImagenVehiculo,
  MantenimientoRequest,
  MantenimientoVehiculo,
  Vehiculo,
  VehiculoDetalle,
  VehiculoRequest,
} from '../../../core/models/vehiculo.model';

@Injectable({ providedIn: 'root' })
export class VehiculosService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/vehiculos`;

  // Categorías
  listarCategorias(): Observable<CategoriaVehiculo[]> {
    return this.http.get<CategoriaVehiculo[]>(`${this.base}/categorias`);
  }
  crearCategoria(req: CategoriaRequest): Observable<CategoriaVehiculo> {
    return this.http.post<CategoriaVehiculo>(`${this.base}/categorias`, req);
  }

  // Vehículos
  listar(page = 0, size = 20, estado?: string, categoriaId?: string, q?: string): Observable<PageResponse<Vehiculo>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) {
      params = params.set('estado', estado);
    }
    if (categoriaId) {
      params = params.set('categoriaId', categoriaId);
    }
    if (q) {
      params = params.set('q', q);
    }
    return this.http.get<PageResponse<Vehiculo>>(this.base, { params });
  }
  obtener(id: string): Observable<VehiculoDetalle> {
    return this.http.get<VehiculoDetalle>(`${this.base}/${id}`);
  }
  crear(req: VehiculoRequest): Observable<Vehiculo> {
    return this.http.post<Vehiculo>(this.base, req);
  }
  actualizar(id: string, req: VehiculoRequest): Observable<Vehiculo> {
    return this.http.put<Vehiculo>(`${this.base}/${id}`, req);
  }
  darDeBaja(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
  cambiarEstado(id: string, estado: EstadoVehiculo): Observable<Vehiculo> {
    return this.http.patch<Vehiculo>(`${this.base}/${id}/estado`, { estado });
  }

  // Imágenes y mantenimientos
  listarImagenes(id: string): Observable<ImagenVehiculo[]> {
    return this.http.get<ImagenVehiculo[]>(`${this.base}/${id}/imagenes`);
  }
  agregarImagen(id: string, req: { url: string; descripcion?: string; orden?: number }): Observable<ImagenVehiculo> {
    return this.http.post<ImagenVehiculo>(`${this.base}/${id}/imagenes`, req);
  }
  listarMantenimientos(id: string): Observable<MantenimientoVehiculo[]> {
    return this.http.get<MantenimientoVehiculo[]>(`${this.base}/${id}/mantenimientos`);
  }
  abrirMantenimiento(id: string, req: MantenimientoRequest): Observable<MantenimientoVehiculo> {
    return this.http.post<MantenimientoVehiculo>(`${this.base}/${id}/mantenimientos`, req);
  }
  cerrarMantenimiento(mantId: string, fechaSalida: string, costo?: number): Observable<MantenimientoVehiculo> {
    return this.http.patch<MantenimientoVehiculo>(`${this.base}/mantenimientos/${mantId}/cerrar`, {
      fechaSalida,
      costo,
    });
  }
}
