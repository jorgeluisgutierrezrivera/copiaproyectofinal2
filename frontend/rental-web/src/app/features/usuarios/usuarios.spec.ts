import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { Usuarios } from './usuarios';
import { UsuariosActions } from './state/usuarios.actions';
import { usuariosFeature } from './state/usuarios.reducer';

describe('Usuarios (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Usuarios],
      providers: [
        provideNoopAnimations(),
        provideMockStore({
          selectors: [
            {
              selector: usuariosFeature.selectItems,
              value: [
                {
                  id: 'u1',
                  keycloakSub: 'kc1',
                  nombre: 'Ana',
                  apellido: 'López',
                  email: 'ana@rental.com',
                  activo: true,
                  rol: { id: 'r1', nombre: 'admin' },
                  permisos: [],
                },
              ],
            },
            { selector: usuariosFeature.selectLoading, value: false },
            { selector: usuariosFeature.selectRoles, value: [] },
            { selector: usuariosFeature.selectError, value: null },
          ],
        }),
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha load y loadRoles al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Usuarios);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(UsuariosActions.load());
    expect(spy).toHaveBeenCalledWith(UsuariosActions.loadRoles());
  });

  it('renderiza los usuarios del estado', () => {
    const fixture = TestBed.createComponent(Usuarios);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('ana@rental.com');
    expect(fixture.nativeElement.textContent).toContain('admin');
  });
});
