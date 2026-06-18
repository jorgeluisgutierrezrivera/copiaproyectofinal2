import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PageResponse } from '../../../core/models/configuracion.model';
import { Pago, PagoDetalle, PagoRequest, Recibo } from '../../../core/models/pago.model';

@Injectable({ providedIn: 'root' })
export class PagosService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/pagos`;

  listar(
    page = 0,
    size = 20,
    estado?: string,
    clienteId?: string,
    tipoOrigen?: string,
    referenciaId?: string,
  ): Observable<PageResponse<Pago>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) {
      params = params.set('estado', estado);
    }
    if (clienteId) {
      params = params.set('clienteId', clienteId);
    }
    if (tipoOrigen) {
      params = params.set('tipoOrigen', tipoOrigen);
    }
    if (referenciaId) {
      params = params.set('referenciaId', referenciaId);
    }
    return this.http.get<PageResponse<Pago>>(this.base, { params });
  }

  obtener(id: string): Observable<PagoDetalle> {
    return this.http.get<PagoDetalle>(`${this.base}/${id}`);
  }

  registrar(req: PagoRequest): Observable<Pago> {
    return this.http.post<Pago>(this.base, req);
  }

  anular(id: string, motivo?: string): Observable<Pago> {
    return this.http.post<Pago>(`${this.base}/${id}/anular`, { motivo });
  }

  emitirRecibo(id: string): Observable<Recibo> {
    return this.http.post<Recibo>(`${this.base}/${id}/recibo`, {});
  }

  obtenerRecibo(id: string): Observable<Recibo> {
    return this.http.get<Recibo>(`${this.base}/${id}/recibo`);
  }
}
