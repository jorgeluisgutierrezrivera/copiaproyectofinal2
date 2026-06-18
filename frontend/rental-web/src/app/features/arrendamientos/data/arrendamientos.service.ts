import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PageResponse } from '../../../core/models/configuracion.model';
import {
  Arrendamiento,
  ArrendamientoDetalle,
  ArrendamientoRequest,
  CargoAdicional,
  CargoRequest,
  Contrato,
  Cuota,
  Inspeccion,
  InspeccionRequest,
} from '../../../core/models/arrendamiento.model';

@Injectable({ providedIn: 'root' })
export class ArrendamientosService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/arrendamientos`;

  listar(
    page = 0,
    size = 20,
    estado?: string,
    clienteId?: string,
    inmuebleId?: string,
  ): Observable<PageResponse<Arrendamiento>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) {
      params = params.set('estado', estado);
    }
    if (clienteId) {
      params = params.set('clienteId', clienteId);
    }
    if (inmuebleId) {
      params = params.set('inmuebleId', inmuebleId);
    }
    return this.http.get<PageResponse<Arrendamiento>>(this.base, { params });
  }

  obtener(id: string): Observable<ArrendamientoDetalle> {
    return this.http.get<ArrendamientoDetalle>(`${this.base}/${id}`);
  }

  crear(req: ArrendamientoRequest): Observable<Arrendamiento> {
    return this.http.post<Arrendamiento>(this.base, req);
  }

  finalizar(id: string, motivo?: string): Observable<Arrendamiento> {
    return this.http.post<Arrendamiento>(`${this.base}/${id}/finalizar`, { motivo });
  }

  cancelar(id: string, motivo?: string): Observable<Arrendamiento> {
    return this.http.post<Arrendamiento>(`${this.base}/${id}/cancelar`, { motivo });
  }

  listarCuotas(id: string): Observable<Cuota[]> {
    return this.http.get<Cuota[]>(`${this.base}/${id}/cuotas`);
  }

  pagarCuota(cuotaId: string, fechaPago?: string): Observable<Cuota> {
    return this.http.patch<Cuota>(`${this.base}/cuotas/${cuotaId}/pagar`, { fechaPago });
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

  listarInspecciones(id: string): Observable<Inspeccion[]> {
    return this.http.get<Inspeccion[]>(`${this.base}/${id}/inspecciones`);
  }

  registrarInspeccion(id: string, req: InspeccionRequest): Observable<Inspeccion> {
    return this.http.post<Inspeccion>(`${this.base}/${id}/inspecciones`, req);
  }
}
