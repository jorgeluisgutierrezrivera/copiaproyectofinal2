import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { ConfigService } from './config.service';

describe('ConfigService', () => {
  let service: ConfigService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/config`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ConfigService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listar() hace GET con paginación', () => {
    service.listar(0, 50).subscribe();
    const req = httpMock.expectOne(`${base}?page=0&size=50`);
    expect(req.request.method).toBe('GET');
    req.flush({
      content: [],
      page: 0,
      size: 50,
      totalElements: 0,
      totalPages: 0,
      first: true,
      last: true,
    });
  });

  it('actualizar() hace PUT a la clave con el cuerpo de cambios', () => {
    service.actualizar('dias_gracia_mora', { valor: '5' }).subscribe();
    const req = httpMock.expectOne(`${base}/dias_gracia_mora`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ valor: '5' });
    req.flush({ id: '1', clave: 'dias_gracia_mora', valor: '5', updatedAt: '' });
  });
});
