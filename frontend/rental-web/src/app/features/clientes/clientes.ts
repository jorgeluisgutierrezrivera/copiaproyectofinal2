import { Component, OnInit, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import { Store } from '@ngrx/store';
import { HasPermisoDirective } from '../../core/auth/has-permiso.directive';
import { Cliente } from '../../core/models/cliente.model';
import { ClientesService } from './data/clientes.service';
import { ClienteForm } from './cliente-form';
import { ListaNegraDialog } from './lista-negra-dialog';
import { ClientesActions } from './state/clientes.actions';
import { clientesFeature } from './state/clientes.reducer';

@Component({
  selector: 'app-clientes',
  imports: [
    FormsModule,
    RouterLink,
    HasPermisoDirective,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  templateUrl: './clientes.html',
  styleUrl: './clientes.scss',
})
export class Clientes implements OnInit {
  private readonly store = inject(Store);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly service = inject(ClientesService);

  protected readonly items = this.store.selectSignal(clientesFeature.selectItems);
  protected readonly loading = this.store.selectSignal(clientesFeature.selectLoading);
  private readonly error = this.store.selectSignal(clientesFeature.selectError);

  protected readonly q = signal('');
  protected readonly estado = signal<string>('');
  protected readonly columnas = ['nombre', 'documento', 'ciudad', 'estado', 'acciones'];

  constructor() {
    effect(() => {
      const err = this.error();
      if (err) {
        this.snackBar.open(err, 'Cerrar', { duration: 4000 });
      }
    });
  }

  ngOnInit(): void {
    this.buscar();
  }

  buscar(): void {
    this.store.dispatch(
      ClientesActions.load({
        page: 0,
        size: 20,
        estado: this.estado() || undefined,
        q: this.q() || undefined,
      }),
    );
  }

  nuevo(): void {
    const ref = this.dialog.open(ClienteForm, { data: {}, width: '560px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.store.dispatch(ClientesActions.create({ req }));
      }
    });
  }

  editar(c: Cliente): void {
    // Cargar el detalle completo (la fila de la lista no trae dirección/departamento/etc.)
    this.service.obtener(c.id).subscribe((detalle) => {
      const ref = this.dialog.open(ClienteForm, { data: { cliente: detalle }, width: '560px' });
      ref.afterClosed().subscribe((req) => {
        if (req) {
          this.store.dispatch(ClientesActions.update({ id: c.id, req }));
        }
      });
    });
  }

  listaNegra(c: Cliente): void {
    const ref = this.dialog.open(ListaNegraDialog, { data: c, width: '440px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.store.dispatch(ClientesActions.listaNegra({ id: c.id, req }));
      }
    });
  }

  darDeBaja(c: Cliente): void {
    if (confirm(`¿Dar de baja al cliente ${c.nombre} ${c.apellido}?`)) {
      this.store.dispatch(ClientesActions.darBaja({ id: c.id }));
    }
  }
}
