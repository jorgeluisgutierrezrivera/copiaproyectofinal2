import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PageResponse } from '../../../core/models/configuracion.model';
import {
  Cliente,
  ClienteDetalle,
  ClienteRequest,
  DocumentoCliente,
  HistorialEstado,
  ListaNegraRequest,
} from '../../../core/models/cliente.model';

@Injectable({ providedIn: 'root' })
export class ClientesService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/clientes`;

  listar(page = 0, size = 20, estado?: string, q?: string): Observable<PageResponse<Cliente>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) {
      params = params.set('estado', estado);
    }
    if (q) {
      params = params.set('q', q);
    }
    return this.http.get<PageResponse<Cliente>>(this.base, { params });
  }

  obtener(id: string): Observable<ClienteDetalle> {
    return this.http.get<ClienteDetalle>(`${this.base}/${id}`);
  }

  crear(req: ClienteRequest): Observable<Cliente> {
    return this.http.post<Cliente>(this.base, req);
  }

  actualizar(id: string, req: ClienteRequest): Observable<Cliente> {
    return this.http.put<Cliente>(`${this.base}/${id}`, req);
  }

  darDeBaja(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  cambiarListaNegra(id: string, req: ListaNegraRequest): Observable<Cliente> {
    return this.http.patch<Cliente>(`${this.base}/${id}/lista-negra`, req);
  }

  listarDocumentos(id: string): Observable<DocumentoCliente[]> {
    return this.http.get<DocumentoCliente[]>(`${this.base}/${id}/documentos`);
  }

  listarHistorial(id: string): Observable<HistorialEstado[]> {
    return this.http.get<HistorialEstado[]>(`${this.base}/${id}/historial`);
  }
}
