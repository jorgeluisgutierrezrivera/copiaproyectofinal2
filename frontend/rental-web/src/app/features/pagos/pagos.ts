import { DecimalPipe } from '@angular/common';
import { Component, OnInit, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import { Store } from '@ngrx/store';
import { HasPermisoDirective } from '../../core/auth/has-permiso.directive';
import { Cliente } from '../../core/models/cliente.model';
import { ClientesService } from '../clientes/data/clientes.service';
import { PagoForm } from './pago-form';
import { PagosActions } from './state/pagos.actions';
import { pagosFeature } from './state/pagos.reducer';

@Component({
  selector: 'app-pagos',
  imports: [
    FormsModule,
    RouterLink,
    DecimalPipe,
    HasPermisoDirective,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatFormFieldModule,
    MatSelectModule,
  ],
  templateUrl: './pagos.html',
  styleUrl: './pagos.scss',
})
export class Pagos implements OnInit {
  private readonly store = inject(Store);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly clientesService = inject(ClientesService);

  protected readonly items = this.store.selectSignal(pagosFeature.selectItems);
  protected readonly loading = this.store.selectSignal(pagosFeature.selectLoading);
  private readonly error = this.store.selectSignal(pagosFeature.selectError);

  protected readonly clientes = signal<Map<string, Cliente>>(new Map());
  protected readonly estado = signal<string>('');
  protected readonly tipoOrigen = signal<string>('');
  protected readonly columnas = ['cliente', 'origen', 'tipo', 'metodo', 'monto', 'estado', 'acciones'];

  constructor() {
    effect(() => {
      const err = this.error();
      if (err) {
        this.snackBar.open(err, 'Cerrar', { duration: 4000 });
      }
    });
  }

  ngOnInit(): void {
    this.clientesService
      .listar(0, 200)
      .subscribe((res) => this.clientes.set(new Map(res.content.map((c) => [c.id, c]))));
    this.buscar();
  }

  buscar(): void {
    this.store.dispatch(
      PagosActions.load({
        page: 0,
        size: 20,
        estado: this.estado() || undefined,
        tipoOrigen: this.tipoOrigen() || undefined,
      }),
    );
  }

  nombreCliente(id: string): string {
    const c = this.clientes().get(id);
    return c ? `${c.nombre} ${c.apellido}` : id.slice(0, 8);
  }

  nuevo(): void {
    const ref = this.dialog.open(PagoForm, { width: '520px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.store.dispatch(PagosActions.create({ req }));
      }
    });
  }
}
