import { Component, OnInit, effect, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { Store } from '@ngrx/store';
import { KeycloakService } from '../../core/auth/keycloak.service';
import { Configuracion as ConfiguracionModel } from '../../core/models/configuracion.model';
import { ConfiguracionForm } from './configuracion-form';
import { ConfigActions } from './state/config.actions';
import { configFeature } from './state/config.reducer';

@Component({
  selector: 'app-configuracion',
  imports: [MatTableModule, MatButtonModule, MatIconModule, MatProgressBarModule],
  templateUrl: './configuracion.html',
  styleUrl: './configuracion.scss',
})
export class Configuracion implements OnInit {
  private readonly store = inject(Store);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly keycloak = inject(KeycloakService);

  protected readonly items = this.store.selectSignal(configFeature.selectItems);
  protected readonly loading = this.store.selectSignal(configFeature.selectLoading);
  private readonly error = this.store.selectSignal(configFeature.selectError);

  protected readonly isAdmin =
    this.keycloak.hasRole('admin') || this.keycloak.hasRole('super_admin');
  protected readonly columnas = this.isAdmin
    ? ['clave', 'valor', 'descripcion', 'acciones']
    : ['clave', 'valor', 'descripcion'];

  constructor() {
    effect(() => {
      const err = this.error();
      if (err) {
        this.snackBar.open(err, 'Cerrar', { duration: 4000 });
      }
    });
  }

  ngOnInit(): void {
    this.store.dispatch(ConfigActions.load());
  }

  editar(item: ConfiguracionModel): void {
    const ref = this.dialog.open(ConfiguracionForm, { data: item, width: '480px' });
    ref.afterClosed().subscribe((cambios) => {
      if (cambios) {
        this.store.dispatch(ConfigActions.update({ clave: item.clave, cambios }));
      }
    });
  }
}
