import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideRouter } from '@angular/router';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { authFeature } from '../../core/auth/state/auth.reducer';
import { Pagos } from './pagos';
import { PagosActions } from './state/pagos.actions';
import { pagosFeature } from './state/pagos.reducer';

describe('Pagos (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Pagos],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting(),
        provideMockStore({
          selectors: [
            {
              selector: pagosFeature.selectItems,
              value: [
                {
                  id: 'p1',
                  clienteId: 'c1',
                  tipoOrigen: 'arrendamiento_inmueble',
                  referenciaId: 'q1',
                  tipoPago: 'cuota',
                  metodoPago: 'efectivo',
                  monto: 2500,
                  estado: 'procesado',
                  createdAt: '',
                },
              ],
            },
            { selector: pagosFeature.selectLoading, value: false },
            { selector: pagosFeature.selectError, value: null },
            { selector: authFeature.selectPermisos, value: ['pagos:crear'] },
          ],
        }),
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha load al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Pagos);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(
      PagosActions.load({ page: 0, size: 20, estado: undefined, tipoOrigen: undefined }),
    );
  });

  it('renderiza el monto y el tipo del pago', () => {
    const fixture = TestBed.createComponent(Pagos);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('2,500');
    expect(fixture.nativeElement.textContent).toContain('cuota');
  });
});
