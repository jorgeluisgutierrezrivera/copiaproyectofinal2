import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { AlquileresService } from './alquileres.service';

describe('AlquileresService', () => {
  let service: AlquileresService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/alquileres-vehiculo`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AlquileresService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listar() arma filtros', () => {
    service.listar(0, 20, 'activo', 'cli1', 'veh1').subscribe();
    const req = httpMock.expectOne(
      (r) =>
        r.url === base &&
        r.params.get('estado') === 'activo' &&
        r.params.get('clienteId') === 'cli1' &&
        r.params.get('vehiculoId') === 'veh1',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0, first: true, last: true });
  });

  it('crear() hace POST con la reserva', () => {
    const reserva = { clienteId: 'c1', vehiculoId: 'v1', fechaInicio: '2026-06-01', fechaFinPrevista: '2026-06-06' };
    service.crear(reserva).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(reserva);
    req.flush({});
  });

  it('entregar() hace POST a /entregar', () => {
    service.entregar('a1', { kmSalida: 1000 }).subscribe();
    const req = httpMock.expectOne(`${base}/a1/entregar`);
    expect(req.request.method).toBe('POST');
    req.flush({});
  });

  it('completar() hace POST a /completar', () => {
    service.completar('a1', { kmRetorno: 2000, fechaFinReal: '2026-06-06' }).subscribe();
    const req = httpMock.expectOne(`${base}/a1/completar`);
    expect(req.request.method).toBe('POST');
    req.flush({});
  });

  it('generarContrato() hace POST a /contrato', () => {
    service.generarContrato('a1').subscribe();
    const req = httpMock.expectOne(`${base}/a1/contrato`);
    expect(req.request.method).toBe('POST');
    req.flush({});
  });
});
