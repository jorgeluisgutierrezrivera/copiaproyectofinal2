import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideRouter } from '@angular/router';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { Auditoria } from './auditoria';
import { AuditoriaActions } from './state/auditoria.actions';
import { auditoriaFeature } from './state/auditoria.reducer';

describe('Auditoria (componente)', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Auditoria],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideMockStore({
          selectors: [
            {
              selector: auditoriaFeature.selectItems,
              value: [
                {
                  id: 'x1',
                  usuarioId: 'u1',
                  tabla: 'clientes',
                  registroId: 'r1',
                  accion: 'crear',
                  createdAt: '2026-06-18T10:00:00Z',
                },
              ],
            },
            { selector: auditoriaFeature.selectLoading, value: false },
            { selector: auditoriaFeature.selectError, value: null },
          ],
        }),
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('despacha load al iniciar', () => {
    const spy = vi.spyOn(store, 'dispatch');
    const fixture = TestBed.createComponent(Auditoria);
    fixture.detectChanges();
    expect(spy).toHaveBeenCalledWith(
      AuditoriaActions.load({ page: 0, size: 20, tabla: undefined, accion: undefined }),
    );
  });

  it('renderiza la tabla y la acción', () => {
    const fixture = TestBed.createComponent(Auditoria);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('clientes');
    expect(fixture.nativeElement.textContent).toContain('crear');
  });
});
