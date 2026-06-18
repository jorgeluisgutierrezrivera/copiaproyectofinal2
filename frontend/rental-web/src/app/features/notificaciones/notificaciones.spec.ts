import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideRouter } from '@angular/router';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { KeycloakService } from '../../core/auth/keycloak.service';
import { Notificaciones } from './notificaciones';
import { NotificacionesActions } from './state/notificaciones.actions';
import { notificacionesFeature } from './state/notificaciones.reducer';

describe('Notificaciones (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Notificaciones],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideHttpClient(),
        provideHttpClientTesting(),
        provideMockStore({
          selectors: [
            {
              selector: notificacionesFeature.selectItems,
              value: [
                {
                  id: 'n1',
                  clienteId: 'c1',
                  canal: 'email',
                  asunto: 'Recordatorio',
                  mensaje: 'Su cuota vence pronto',
                  estado: 'pendiente',
                  intentos: 0,
                  createdAt: '',
                },
              ],
            },
            { selector: notificacionesFeature.selectLoading, value: false },
            { selector: notificacionesFeature.selectError, value: null },
          ],
        }),
        { provide: KeycloakService, useValue: { hasRole: () => true } },
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha load al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Notificaciones);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(
      NotificacionesActions.load({ page: 0, size: 20, estado: undefined, canal: undefined }),
    );
  });

  it('renderiza el asunto y el canal', () => {
    const fixture = TestBed.createComponent(Notificaciones);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Recordatorio');
    expect(fixture.nativeElement.textContent).toContain('email');
  });
});
