import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { InmueblesService } from './inmuebles.service';

describe('InmueblesService', () => {
  let service: InmueblesService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/inmuebles`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(InmueblesService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listarTipos() hace GET a /tipos', () => {
    service.listarTipos().subscribe();
    const req = httpMock.expectOne(`${base}/tipos`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('listar() arma filtros', () => {
    service.listar(0, 20, 'disponible', 'tipo1', 'Santa Cruz', 'casa').subscribe();
    const req = httpMock.expectOne(
      (r) =>
        r.url === base &&
        r.params.get('estado') === 'disponible' &&
        r.params.get('tipoId') === 'tipo1' &&
        r.params.get('ciudad') === 'Santa Cruz' &&
        r.params.get('q') === 'casa',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0, first: true, last: true });
  });

  it('cambiarEstado() hace PATCH', () => {
    service.cambiarEstado('i1', 'arrendado').subscribe();
    const req = httpMock.expectOne(`${base}/i1/estado`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ estado: 'arrendado' });
    req.flush({});
  });

  it('agregarCaracteristica() hace POST', () => {
    service.agregarCaracteristica('i1', 'Piscina').subscribe();
    const req = httpMock.expectOne(`${base}/i1/caracteristicas`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ caracteristica: 'Piscina' });
    req.flush({});
  });
});
