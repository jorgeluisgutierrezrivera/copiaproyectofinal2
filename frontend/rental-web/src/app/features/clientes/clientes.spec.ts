import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { authFeature } from '../../core/auth/state/auth.reducer';
import { Clientes } from './clientes';
import { ClientesActions } from './state/clientes.actions';
import { clientesFeature } from './state/clientes.reducer';

describe('Clientes (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Clientes],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideMockStore({
          selectors: [
            {
              selector: clientesFeature.selectItems,
              value: [
                {
                  id: 'c1',
                  nombre: 'Ana',
                  apellido: 'López',
                  nroDocumento: '12345',
                  tipoDocumento: 'ci',
                  ciudad: 'La Paz',
                  estado: 'activo',
                  listaNegra: false,
                  createdAt: '',
                },
              ],
            },
            { selector: clientesFeature.selectLoading, value: false },
            { selector: clientesFeature.selectError, value: null },
            { selector: authFeature.selectPermisos, value: ['clientes:crear', 'clientes:editar'] },
          ],
        }),
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha load al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Clientes);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(
      ClientesActions.load({ page: 0, size: 20, estado: undefined, q: undefined }),
    );
  });

  it('renderiza los clientes', () => {
    const fixture = TestBed.createComponent(Clientes);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Ana');
    expect(fixture.nativeElement.textContent).toContain('12345');
  });
});
