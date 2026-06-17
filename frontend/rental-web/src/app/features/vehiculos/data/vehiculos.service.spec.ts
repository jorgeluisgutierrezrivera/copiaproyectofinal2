import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { VehiculosService } from './vehiculos.service';

describe('VehiculosService', () => {
  let service: VehiculosService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/vehiculos`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(VehiculosService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listarCategorias() hace GET a /categorias', () => {
    service.listarCategorias().subscribe();
    const req = httpMock.expectOne(`${base}/categorias`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('listar() arma filtros', () => {
    service.listar(0, 20, 'disponible', 'cat1', 'toyota').subscribe();
    const req = httpMock.expectOne(
      (r) =>
        r.url === base &&
        r.params.get('estado') === 'disponible' &&
        r.params.get('categoriaId') === 'cat1' &&
        r.params.get('q') === 'toyota',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0, first: true, last: true });
  });

  it('cambiarEstado() hace PATCH', () => {
    service.cambiarEstado('v1', 'en_alquiler').subscribe();
    const req = httpMock.expectOne(`${base}/v1/estado`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ estado: 'en_alquiler' });
    req.flush({});
  });
});
