import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { authFeature } from '../../core/auth/state/auth.reducer';
import { Vehiculos } from './vehiculos';
import { VehiculosActions } from './state/vehiculos.actions';
import { vehiculosFeature } from './state/vehiculos.reducer';

describe('Vehiculos (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Vehiculos],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideMockStore({
          selectors: [
            {
              selector: vehiculosFeature.selectItems,
              value: [
                {
                  id: 'v1',
                  categoriaId: 'c1',
                  marca: 'Toyota',
                  modelo: 'Corolla',
                  anio: 2022,
                  placa: 'ABC-123',
                  estado: 'disponible',
                  kilometrajeActual: 0,
                  createdAt: '',
                },
              ],
            },
            { selector: vehiculosFeature.selectCategorias, value: [{ id: 'c1', nombre: 'Sedán' }] },
            { selector: vehiculosFeature.selectLoading, value: false },
            { selector: vehiculosFeature.selectError, value: null },
            { selector: authFeature.selectPermisos, value: ['vehiculos:crear', 'vehiculos:editar'] },
          ],
        }),
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha loadCategorias y load al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Vehiculos);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(VehiculosActions.loadCategorias({}));
    expect(spy).toHaveBeenCalledWith(
      VehiculosActions.load({ page: 0, size: 20, estado: undefined, categoriaId: undefined, q: undefined }),
    );
  });

  it('renderiza los vehículos y la categoría', () => {
    const fixture = TestBed.createComponent(Vehiculos);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('ABC-123');
    expect(fixture.nativeElement.textContent).toContain('Sedán');
  });
});
