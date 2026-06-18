import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { PagosService } from './pagos.service';

describe('PagosService', () => {
  let service: PagosService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/pagos`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(PagosService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listar() arma filtros', () => {
    service.listar(0, 20, 'procesado', 'cli1', 'arrendamiento_inmueble', 'ref1').subscribe();
    const req = httpMock.expectOne(
      (r) =>
        r.url === base &&
        r.params.get('estado') === 'procesado' &&
        r.params.get('clienteId') === 'cli1' &&
        r.params.get('tipoOrigen') === 'arrendamiento_inmueble' &&
        r.params.get('referenciaId') === 'ref1',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0, first: true, last: true });
  });

  it('registrar() hace POST con el pago', () => {
    const body = {
      clienteId: 'c1',
      tipoOrigen: 'arrendamiento_inmueble' as const,
      referenciaId: 'q1',
      tipoPago: 'cuota' as const,
      metodoPago: 'efectivo' as const,
      monto: 2500,
    };
    service.registrar(body).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({});
  });

  it('anular() hace POST a /anular', () => {
    service.anular('p1', 'error').subscribe();
    const req = httpMock.expectOne(`${base}/p1/anular`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ motivo: 'error' });
    req.flush({});
  });

  it('emitirRecibo() hace POST a /recibo', () => {
    service.emitirRecibo('p1').subscribe();
    const req = httpMock.expectOne(`${base}/p1/recibo`);
    expect(req.request.method).toBe('POST');
    req.flush({});
  });
});
