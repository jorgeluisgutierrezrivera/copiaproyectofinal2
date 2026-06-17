import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PageResponse } from '../../../core/models/configuracion.model';
import {
  CaracteristicaInmueble,
  EstadoInmueble,
  ImagenInmueble,
  Inmueble,
  InmuebleDetalle,
  InmuebleRequest,
  MantenimientoInmueble,
  MantenimientoRequest,
  TipoInmueble,
  TipoRequest,
} from '../../../core/models/inmueble.model';

@Injectable({ providedIn: 'root' })
export class InmueblesService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/inmuebles`;

  // Tipos
  listarTipos(): Observable<TipoInmueble[]> {
    return this.http.get<TipoInmueble[]>(`${this.base}/tipos`);
  }
  crearTipo(req: TipoRequest): Observable<TipoInmueble> {
    return this.http.post<TipoInmueble>(`${this.base}/tipos`, req);
  }

  // Inmuebles
  listar(page = 0, size = 20, estado?: string, tipoId?: string, ciudad?: string, q?: string): Observable<PageResponse<Inmueble>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) {
      params = params.set('estado', estado);
    }
    if (tipoId) {
      params = params.set('tipoId', tipoId);
    }
    if (ciudad) {
      params = params.set('ciudad', ciudad);
    }
    if (q) {
      params = params.set('q', q);
    }
    return this.http.get<PageResponse<Inmueble>>(this.base, { params });
  }
  obtener(id: string): Observable<InmuebleDetalle> {
    return this.http.get<InmuebleDetalle>(`${this.base}/${id}`);
  }
  crear(req: InmuebleRequest): Observable<Inmueble> {
    return this.http.post<Inmueble>(this.base, req);
  }
  actualizar(id: string, req: InmuebleRequest): Observable<Inmueble> {
    return this.http.put<Inmueble>(`${this.base}/${id}`, req);
  }
  darDeBaja(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
  cambiarEstado(id: string, estado: EstadoInmueble): Observable<Inmueble> {
    return this.http.patch<Inmueble>(`${this.base}/${id}/estado`, { estado });
  }

  // Imágenes
  listarImagenes(id: string): Observable<ImagenInmueble[]> {
    return this.http.get<ImagenInmueble[]>(`${this.base}/${id}/imagenes`);
  }
  agregarImagen(id: string, req: { url: string; descripcion?: string; orden?: number }): Observable<ImagenInmueble> {
    return this.http.post<ImagenInmueble>(`${this.base}/${id}/imagenes`, req);
  }

  // Características
  listarCaracteristicas(id: string): Observable<CaracteristicaInmueble[]> {
    return this.http.get<CaracteristicaInmueble[]>(`${this.base}/${id}/caracteristicas`);
  }
  agregarCaracteristica(id: string, caracteristica: string): Observable<CaracteristicaInmueble> {
    return this.http.post<CaracteristicaInmueble>(`${this.base}/${id}/caracteristicas`, { caracteristica });
  }
  eliminarCaracteristica(caracteristicaId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/caracteristicas/${caracteristicaId}`);
  }

  // Mantenimientos
  listarMantenimientos(id: string): Observable<MantenimientoInmueble[]> {
    return this.http.get<MantenimientoInmueble[]>(`${this.base}/${id}/mantenimientos`);
  }
  abrirMantenimiento(id: string, req: MantenimientoRequest): Observable<MantenimientoInmueble> {
    return this.http.post<MantenimientoInmueble>(`${this.base}/${id}/mantenimientos`, req);
  }
  cerrarMantenimiento(mantId: string, fechaEjecucion: string, costo?: number): Observable<MantenimientoInmueble> {
    return this.http.patch<MantenimientoInmueble>(`${this.base}/mantenimientos/${mantId}/cerrar`, {
      fechaEjecucion,
      costo,
    });
  }
}
