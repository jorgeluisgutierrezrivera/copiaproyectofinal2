import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { environment } from '../../../environments/environment';
import { Dashboard } from './dashboard';

describe('Dashboard (componente)', () => {
  let httpMock: HttpTestingController;
  const base = `${environment.apiBaseUrl}/api/v1/dashboard`;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [provideNoopAnimations(), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  it('carga y renderiza los KPIs', () => {
    const fixture = TestBed.createComponent(Dashboard);
    fixture.detectChanges();
    const req = httpMock.expectOne(`${base}/resumen`);
    req.flush({
      vehiculosTotal: 10,
      vehiculosDisponibles: 7,
      vehiculosEnAlquiler: 3,
      inmueblesTotal: 4,
      inmueblesDisponibles: 2,
      inmueblesArrendados: 2,
      alquileresActivos: 3,
      arrendamientosActivos: 1,
      clientesTotal: 9,
      pagosProcesados: 6,
      generadoAt: '2026-06-18T10:00:00Z',
    });
    fixture.detectChanges();
    const text = fixture.nativeElement.textContent;
    expect(text).toContain('Flota');
    expect(text).toContain('7');
    expect(text).toContain('9');
  });

  it('calcula el porcentaje de disponibilidad', () => {
    const fixture = TestBed.createComponent(Dashboard);
    fixture.detectChanges();
    httpMock.expectOne(`${base}/resumen`).flush({
      vehiculosTotal: 10,
      vehiculosDisponibles: 5,
      vehiculosEnAlquiler: 5,
      inmueblesTotal: 0,
      inmueblesDisponibles: 0,
      inmueblesArrendados: 0,
      alquileresActivos: 0,
      arrendamientosActivos: 0,
      clientesTotal: 0,
      pagosProcesados: 0,
      generadoAt: '',
    });
    const cmp = fixture.componentInstance as unknown as { pct(a: number, b: number): number };
    expect(cmp.pct(5, 10)).toBe(50);
    expect(cmp.pct(1, 0)).toBe(0);
  });
});
