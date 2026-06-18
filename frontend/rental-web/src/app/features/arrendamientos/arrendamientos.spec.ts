import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideRouter } from '@angular/router';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { authFeature } from '../../core/auth/state/auth.reducer';
import { Arrendamientos } from './arrendamientos';
import { ArrendamientosActions } from './state/arrendamientos.actions';
import { arrendamientosFeature } from './state/arrendamientos.reducer';

describe('Arrendamientos (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Arrendamientos],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting(),
        provideMockStore({
          selectors: [
            {
              selector: arrendamientosFeature.selectItems,
              value: [
                {
                  id: 'a1',
                  clienteId: 'c1',
                  inmuebleId: 'i1',
                  fechaInicio: '2026-07-01',
                  fechaFin: '2026-12-01',
                  canonMensual: 2500,
                  estado: 'activo',
                  createdAt: '',
                },
              ],
            },
            { selector: arrendamientosFeature.selectLoading, value: false },
            { selector: arrendamientosFeature.selectError, value: null },
            { selector: authFeature.selectPermisos, value: ['arrend:crear'] },
          ],
        }),
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha load al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Arrendamientos);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(ArrendamientosActions.load({ page: 0, size: 20, estado: undefined }));
  });

  it('renderiza el período y el canon del arrendamiento', () => {
    const fixture = TestBed.createComponent(Arrendamientos);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('2026-07-01');
    expect(fixture.nativeElement.textContent).toContain('2,500');
  });
});
