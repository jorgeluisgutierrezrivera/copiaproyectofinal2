import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Auditoria } from '../../../core/models/auditoria.model';
import { PageResponse } from '../../../core/models/configuracion.model';
import { environment } from '../../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuditoriaService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/auditoria`;

  listar(
    page = 0,
    size = 20,
    tabla?: string,
    accion?: string,
    usuarioId?: string,
    desde?: string,
    hasta?: string,
  ): Observable<PageResponse<Auditoria>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (tabla) {
      params = params.set('tabla', tabla);
    }
    if (accion) {
      params = params.set('accion', accion);
    }
    if (usuarioId) {
      params = params.set('usuarioId', usuarioId);
    }
    if (desde) {
      params = params.set('desde', desde);
    }
    if (hasta) {
      params = params.set('hasta', hasta);
    }
    return this.http.get<PageResponse<Auditoria>>(this.base, { params });
  }

  obtener(id: string): Observable<Auditoria> {
    return this.http.get<Auditoria>(`${this.base}/${id}`);
  }

  lineaDeTiempo(tabla: string, registroId: string): Observable<Auditoria[]> {
    return this.http.get<Auditoria[]>(`${this.base}/registro/${tabla}/${registroId}`);
  }
}
