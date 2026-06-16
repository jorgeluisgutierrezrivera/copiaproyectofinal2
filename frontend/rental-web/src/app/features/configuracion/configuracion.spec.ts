import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { KeycloakService } from '../../core/auth/keycloak.service';
import { Configuracion } from './configuracion';
import { ConfigActions } from './state/config.actions';
import { configFeature } from './state/config.reducer';

describe('Configuracion (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Configuracion],
      providers: [
        provideNoopAnimations(),
        provideMockStore({
          selectors: [
            {
              selector: configFeature.selectItems,
              value: [
                { id: '1', clave: 'moneda', valor: 'BOB', descripcion: 'Moneda', updatedAt: '' },
              ],
            },
            { selector: configFeature.selectLoading, value: false },
            { selector: configFeature.selectError, value: null },
          ],
        }),
        { provide: KeycloakService, useValue: { hasRole: () => true } },
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha load al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Configuracion);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(ConfigActions.load());
  });

  it('renderiza los parámetros del estado', () => {
    const fixture = TestBed.createComponent(Configuracion);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('moneda');
    expect(fixture.nativeElement.textContent).toContain('BOB');
  });
});
