import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PageResponse } from '../../../core/models/configuracion.model';
import { Notificacion, NotificacionRequest, RecordatorioRequest } from '../../../core/models/notificacion.model';

@Injectable({ providedIn: 'root' })
export class NotificacionesService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/notificaciones`;

  listar(page = 0, size = 20, estado?: string, clienteId?: string, canal?: string): Observable<PageResponse<Notificacion>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) {
      params = params.set('estado', estado);
    }
    if (clienteId) {
      params = params.set('clienteId', clienteId);
    }
    if (canal) {
      params = params.set('canal', canal);
    }
    return this.http.get<PageResponse<Notificacion>>(this.base, { params });
  }

  obtener(id: string): Observable<Notificacion> {
    return this.http.get<Notificacion>(`${this.base}/${id}`);
  }

  registrar(req: NotificacionRequest): Observable<Notificacion> {
    return this.http.post<Notificacion>(this.base, req);
  }

  enviar(id: string): Observable<Notificacion> {
    return this.http.post<Notificacion>(`${this.base}/${id}/enviar`, {});
  }

  reintentar(id: string): Observable<Notificacion> {
    return this.http.post<Notificacion>(`${this.base}/${id}/reintentar`, {});
  }

  recordatoriosCuotas(req: RecordatorioRequest): Observable<Notificacion[]> {
    return this.http.post<Notificacion[]>(`${this.base}/recordatorios-cuotas`, req);
  }
}
