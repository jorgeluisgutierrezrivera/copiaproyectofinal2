import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  Configuracion,
  ConfiguracionUpdate,
  PageResponse,
} from '../../../core/models/configuracion.model';

@Injectable({ providedIn: 'root' })
export class ConfigService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/config`;

  listar(page = 0, size = 100): Observable<PageResponse<Configuracion>> {
    return this.http.get<PageResponse<Configuracion>>(`${this.base}?page=${page}&size=${size}`);
  }

  obtener(clave: string): Observable<Configuracion> {
    return this.http.get<Configuracion>(`${this.base}/${clave}`);
  }

  actualizar(clave: string, cambios: ConfiguracionUpdate): Observable<Configuracion> {
    return this.http.put<Configuracion>(`${this.base}/${clave}`, cambios);
  }
}
