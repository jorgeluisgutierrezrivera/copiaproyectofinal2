import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { ArrendamientosService } from './arrendamientos.service';

describe('ArrendamientosService', () => {
  let service: ArrendamientosService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/arrendamientos`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ArrendamientosService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listar() arma filtros', () => {
    service.listar(0, 20, 'activo', 'cli1', 'inm1').subscribe();
    const req = httpMock.expectOne(
      (r) =>
        r.url === base &&
        r.params.get('estado') === 'activo' &&
        r.params.get('clienteId') === 'cli1' &&
        r.params.get('inmuebleId') === 'inm1',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0, first: true, last: true });
  });

  it('crear() hace POST con el arrendamiento', () => {
    const body = { clienteId: 'c1', inmuebleId: 'i1', fechaInicio: '2026-07-01', fechaFin: '2026-12-01' };
    service.crear(body).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({});
  });

  it('pagarCuota() hace PATCH a /cuotas/{id}/pagar', () => {
    service.pagarCuota('q1').subscribe();
    const req = httpMock.expectOne(`${base}/cuotas/q1/pagar`);
    expect(req.request.method).toBe('PATCH');
    req.flush({});
  });

  it('finalizar() hace POST a /finalizar', () => {
    service.finalizar('a1', 'fin').subscribe();
    const req = httpMock.expectOne(`${base}/a1/finalizar`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ motivo: 'fin' });
    req.flush({});
  });

  it('registrarInspeccion() hace POST a /inspecciones', () => {
    service.registrarInspeccion('a1', { tipo: 'entrada', fecha: '2026-07-01' }).subscribe();
    const req = httpMock.expectOne(`${base}/a1/inspecciones`);
    expect(req.request.method).toBe('POST');
    req.flush({});
  });
});
