import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { authFeature } from '../../core/auth/state/auth.reducer';
import { Inmuebles } from './inmuebles';
import { InmueblesActions } from './state/inmuebles.actions';
import { inmueblesFeature } from './state/inmuebles.reducer';

describe('Inmuebles (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Inmuebles],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideMockStore({
          selectors: [
            {
              selector: inmueblesFeature.selectItems,
              value: [
                {
                  id: 'i1',
                  tipoId: 't1',
                  nombre: 'Casa Equipetrol',
                  ciudad: 'Santa Cruz',
                  direccion: 'Av. San Martín',
                  habitaciones: 3,
                  banos: 2,
                  precioMes: 2500,
                  estado: 'disponible',
                  createdAt: '',
                },
              ],
            },
            { selector: inmueblesFeature.selectTipos, value: [{ id: 't1', nombre: 'Casa' }] },
            { selector: inmueblesFeature.selectLoading, value: false },
            { selector: inmueblesFeature.selectError, value: null },
            { selector: authFeature.selectPermisos, value: ['inmuebles:crear', 'inmuebles:editar'] },
          ],
        }),
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha loadTipos y load al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Inmuebles);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(InmueblesActions.loadTipos({}));
    expect(spy).toHaveBeenCalledWith(
      InmueblesActions.load({ page: 0, size: 20, estado: undefined, tipoId: undefined, ciudad: undefined, q: undefined }),
    );
  });

  it('renderiza el inmueble y su tipo', () => {
    const fixture = TestBed.createComponent(Inmuebles);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Casa Equipetrol');
    expect(fixture.nativeElement.textContent).toContain('Casa');
  });
});
