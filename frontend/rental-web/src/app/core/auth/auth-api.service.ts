import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../models/configuracion.model';
import { Rol, Usuario, UsuarioUpdate } from '../models/usuario.model';

@Injectable({ providedIn: 'root' })
export class AuthApiService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/api/v1/auth`;

  me(): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.base}/usuarios/me`);
  }

  listarUsuarios(page = 0, size = 50): Observable<PageResponse<Usuario>> {
    return this.http.get<PageResponse<Usuario>>(`${this.base}/usuarios?page=${page}&size=${size}`);
  }

  actualizarUsuario(id: string, cambios: UsuarioUpdate): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.base}/usuarios/${id}`, cambios);
  }

  listarRoles(): Observable<Rol[]> {
    return this.http.get<Rol[]>(`${this.base}/roles`);
  }
}
