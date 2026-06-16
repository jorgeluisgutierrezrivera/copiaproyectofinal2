import { Component, OnInit, effect, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { Store } from '@ngrx/store';
import { Usuario } from '../../core/models/usuario.model';
import { UsuarioForm } from './usuario-form';
import { UsuariosActions } from './state/usuarios.actions';
import { usuariosFeature } from './state/usuarios.reducer';

@Component({
  selector: 'app-usuarios',
  imports: [MatTableModule, MatButtonModule, MatIconModule, MatProgressBarModule],
  templateUrl: './usuarios.html',
  styleUrl: './usuarios.scss',
})
export class Usuarios implements OnInit {
  private readonly store = inject(Store);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly items = this.store.selectSignal(usuariosFeature.selectItems);
  protected readonly loading = this.store.selectSignal(usuariosFeature.selectLoading);
  private readonly roles = this.store.selectSignal(usuariosFeature.selectRoles);
  private readonly error = this.store.selectSignal(usuariosFeature.selectError);

  protected readonly columnas = ['nombre', 'email', 'rol', 'activo', 'acciones'];

  constructor() {
    effect(() => {
      const err = this.error();
      if (err) {
        this.snackBar.open(err, 'Cerrar', { duration: 4000 });
      }
    });
  }

  ngOnInit(): void {
    this.store.dispatch(UsuariosActions.load());
    this.store.dispatch(UsuariosActions.loadRoles());
  }

  editar(usuario: Usuario): void {
    const ref = this.dialog.open(UsuarioForm, {
      data: { usuario, roles: this.roles() },
      width: '480px',
    });
    ref.afterClosed().subscribe((cambios) => {
      if (cambios) {
        this.store.dispatch(UsuariosActions.update({ id: usuario.id, cambios }));
      }
    });
  }
}
