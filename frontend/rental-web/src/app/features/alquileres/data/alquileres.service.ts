import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PageResponse } from '../../../core/models/configuracion.model';
import {
  Alquiler,
  AlquilerDetalle,
  CargoAdicional,
  CargoRequest,
  Contrato,
  DevolucionRequest,
  EntregaRequest,
  ReservaRequest,
} from '../../../core/models/alquiler.model';

@Injectable({ providedIn: 'root' })
export class AlquileresService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/alquileres-vehiculo`;

  listar(
    page = 0,
    size = 20,
    estado?: string,
    clienteId?: string,
    vehiculoId?: string,
  ): Observable<PageResponse<Alquiler>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) {
      params = params.set('estado', estado);
    }
    if (clienteId) {
      params = params.set('clienteId', clienteId);
    }
    if (vehiculoId) {
      params = params.set('vehiculoId', vehiculoId);
    }
    return this.http.get<PageResponse<Alquiler>>(this.base, { params });
  }

  obtener(id: string): Observable<AlquilerDetalle> {
    return this.http.get<AlquilerDetalle>(`${this.base}/${id}`);
  }

  crear(req: ReservaRequest): Observable<Alquiler> {
    return this.http.post<Alquiler>(this.base, req);
  }

  entregar(id: string, req: EntregaRequest): Observable<Alquiler> {
    return this.http.post<Alquiler>(`${this.base}/${id}/entregar`, req);
  }

  completar(id: string, req: DevolucionRequest): Observable<Alquiler> {
    return this.http.post<Alquiler>(`${this.base}/${id}/completar`, req);
  }

  cancelar(id: string, motivo?: string): Observable<Alquiler> {
    return this.http.post<Alquiler>(`${this.base}/${id}/cancelar`, { motivo });
  }

  listarCargos(id: string): Observable<CargoAdicional[]> {
    return this.http.get<CargoAdicional[]>(`${this.base}/${id}/cargos`);
  }

  agregarCargo(id: string, req: CargoRequest): Observable<CargoAdicional> {
    return this.http.post<CargoAdicional>(`${this.base}/${id}/cargos`, req);
  }

  generarContrato(id: string): Observable<Contrato> {
    return this.http.post<Contrato>(`${this.base}/${id}/contrato`, {});
  }

  obtenerContrato(id: string): Observable<Contrato> {
    return this.http.get<Contrato>(`${this.base}/${id}/contrato`);
  }
}
