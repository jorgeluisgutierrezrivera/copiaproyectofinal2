import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideRouter } from '@angular/router';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { authFeature } from '../../core/auth/state/auth.reducer';
import { Alquileres } from './alquileres';
import { AlquileresActions } from './state/alquileres.actions';
import { alquileresFeature } from './state/alquileres.reducer';

describe('Alquileres (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Alquileres],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting(),
        provideMockStore({
          selectors: [
            {
              selector: alquileresFeature.selectItems,
              value: [
                {
                  id: 'a1',
                  clienteId: 'c1',
                  vehiculoId: 'v1',
                  fechaInicio: '2026-06-01',
                  fechaFinPrevista: '2026-06-06',
                  estado: 'reservado',
                  precioDia: 50,
                  totalEstimado: 250,
                  createdAt: '',
                },
              ],
            },
            { selector: alquileresFeature.selectLoading, value: false },
            { selector: alquileresFeature.selectError, value: null },
            { selector: authFeature.selectPermisos, value: ['alquileres_v:crear'] },
          ],
        }),
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha load al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Alquileres);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(AlquileresActions.load({ page: 0, size: 20, estado: undefined }));
  });

  it('renderiza el período y el total del alquiler', () => {
    const fixture = TestBed.createComponent(Alquileres);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('2026-06-01');
    expect(fixture.nativeElement.textContent).toContain('250');
  });
});
