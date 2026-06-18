import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { NotificacionesService } from './notificaciones.service';

describe('NotificacionesService', () => {
  let service: NotificacionesService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/notificaciones`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(NotificacionesService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listar() arma filtros', () => {
    service.listar(0, 20, 'pendiente', 'cli1', 'email').subscribe();
    const req = httpMock.expectOne(
      (r) =>
        r.url === base &&
        r.params.get('estado') === 'pendiente' &&
        r.params.get('clienteId') === 'cli1' &&
        r.params.get('canal') === 'email',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0, first: true, last: true });
  });

  it('registrar() hace POST', () => {
    const body = { clienteId: 'c1', canal: 'email' as const, mensaje: 'Hola' };
    service.registrar(body).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({});
  });

  it('enviar() hace POST a /enviar', () => {
    service.enviar('n1').subscribe();
    const req = httpMock.expectOne(`${base}/n1/enviar`);
    expect(req.request.method).toBe('POST');
    req.flush({});
  });

  it('recordatoriosCuotas() hace POST a /recordatorios-cuotas', () => {
    service.recordatoriosCuotas({ arrendamientoId: 'a1', clienteId: 'c1', canal: 'email' }).subscribe();
    const req = httpMock.expectOne(`${base}/recordatorios-cuotas`);
    expect(req.request.method).toBe('POST');
    req.flush([]);
  });
});
