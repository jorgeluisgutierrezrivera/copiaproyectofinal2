import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { AuditoriaService } from './auditoria.service';

describe('AuditoriaService', () => {
  let service: AuditoriaService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/auditoria`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuditoriaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listar() arma filtros', () => {
    service.listar(0, 20, 'clientes', 'crear').subscribe();
    const req = httpMock.expectOne(
      (r) => r.url === base && r.params.get('tabla') === 'clientes' && r.params.get('accion') === 'crear',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0, first: true, last: true });
  });

  it('lineaDeTiempo() hace GET a /registro/{tabla}/{id}', () => {
    service.lineaDeTiempo('alquileres', 'a1').subscribe();
    const req = httpMock.expectOne(`${base}/registro/alquileres/a1`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('obtener() hace GET por id', () => {
    service.obtener('x1').subscribe();
    const req = httpMock.expectOne(`${base}/x1`);
    expect(req.request.method).toBe('GET');
    req.flush({});
  });
});
