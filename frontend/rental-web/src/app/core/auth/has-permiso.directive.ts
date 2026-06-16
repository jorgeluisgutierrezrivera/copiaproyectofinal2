import { Directive, Input, TemplateRef, ViewContainerRef, effect, inject, signal } from '@angular/core';
import { Store } from '@ngrx/store';
import { authFeature } from './state/auth.reducer';

/**
 * Muestra el contenido solo si el usuario tiene el permiso indicado.
 * Uso: <button *appHasPermiso="'configuracion:editar'">Editar</button>
 */
@Directive({
  selector: '[appHasPermiso]',
})
export class HasPermisoDirective {
  private readonly tpl = inject(TemplateRef<unknown>);
  private readonly vcr = inject(ViewContainerRef);
  private readonly store = inject(Store);

  private readonly permisos = this.store.selectSignal(authFeature.selectPermisos);
  private readonly requerido = signal<string | null>(null);
  private visible = false;

  @Input({ required: true })
  set appHasPermiso(permiso: string) {
    this.requerido.set(permiso);
  }

  constructor() {
    effect(() => {
      const need = this.requerido();
      const tiene = !!need && this.permisos().includes(need);
      if (tiene && !this.visible) {
        this.vcr.createEmbeddedView(this.tpl);
        this.visible = true;
      } else if (!tiene && this.visible) {
        this.vcr.clear();
        this.visible = false;
      }
    });
  }
}
