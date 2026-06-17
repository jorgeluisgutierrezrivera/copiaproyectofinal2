import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../../environments/environment';
import { ClientesService } from './clientes.service';

describe('ClientesService', () => {
  let service: ClientesService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/clientes`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ClientesService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listar() arma los query params', () => {
    service.listar(0, 20, 'activo', 'ana').subscribe();
    const req = httpMock.expectOne(
      (r) => r.url === base && r.params.get('estado') === 'activo' && r.params.get('q') === 'ana',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0, first: true, last: true });
  });

  it('crear() hace POST', () => {
    service.crear({ nombre: 'A', apellido: 'B', nroDocumento: 'D1', tipoDocumento: 'ci' }).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    req.flush({});
  });

  it('cambiarListaNegra() hace PATCH', () => {
    service.cambiarListaNegra('c1', { enLista: true, motivo: 'x' }).subscribe();
    const req = httpMock.expectOne(`${base}/c1/lista-negra`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ enLista: true, motivo: 'x' });
    req.flush({});
  });
});
