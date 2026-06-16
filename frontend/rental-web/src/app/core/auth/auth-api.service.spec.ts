import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { AuthApiService } from './auth-api.service';

describe('AuthApiService', () => {
  let service: AuthApiService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/auth`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('me() hace GET a /usuarios/me', () => {
    service.me().subscribe();
    const req = httpMock.expectOne(`${base}/usuarios/me`);
    expect(req.request.method).toBe('GET');
    req.flush({});
  });

  it('actualizarUsuario() hace PUT con cambios', () => {
    service.actualizarUsuario('u1', { activo: false }).subscribe();
    const req = httpMock.expectOne(`${base}/usuarios/u1`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ activo: false });
    req.flush({});
  });

  it('listarRoles() hace GET a /roles', () => {
    service.listarRoles().subscribe();
    const req = httpMock.expectOne(`${base}/roles`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });
});
