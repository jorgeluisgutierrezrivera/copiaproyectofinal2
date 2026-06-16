import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { HasPermisoDirective } from './has-permiso.directive';
import { authFeature } from './state/auth.reducer';

@Component({
  imports: [HasPermisoDirective],
  template: `<span *appHasPermiso="'configuracion:editar'">SECRETO</span>`,
})
class HostComponent {}

describe('HasPermisoDirective', () => {
  let store: MockStore;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HostComponent],
      providers: [
        provideMockStore({
          selectors: [{ selector: authFeature.selectPermisos, value: ['configuracion:editar'] }],
        }),
      ],
    }).compileComponents();
    store = TestBed.inject(MockStore);
  });

  it('muestra el contenido si el permiso está presente', () => {
    const fixture = TestBed.createComponent(HostComponent);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('SECRETO');
  });

  it('oculta el contenido si el permiso no está', () => {
    store.overrideSelector(authFeature.selectPermisos, []);
    store.refreshState();
    const fixture = TestBed.createComponent(HostComponent);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).not.toContain('SECRETO');
  });
});
