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
import { Vehiculo } from '../../core/models/vehiculo.model';
import { ClientesService } from '../clientes/data/clientes.service';
import { VehiculosService } from '../vehiculos/data/vehiculos.service';
import { ReservaForm } from './reserva-form';
import { AlquileresActions } from './state/alquileres.actions';
import { alquileresFeature } from './state/alquileres.reducer';

@Component({
  selector: 'app-alquileres',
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
  templateUrl: './alquileres.html',
  styleUrl: './alquileres.scss',
})
export class Alquileres implements OnInit {
  private readonly store = inject(Store);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly clientesService = inject(ClientesService);
  private readonly vehiculosService = inject(VehiculosService);

  protected readonly items = this.store.selectSignal(alquileresFeature.selectItems);
  protected readonly loading = this.store.selectSignal(alquileresFeature.selectLoading);
  private readonly error = this.store.selectSignal(alquileresFeature.selectError);

  protected readonly clientes = signal<Map<string, Cliente>>(new Map());
  protected readonly vehiculos = signal<Map<string, Vehiculo>>(new Map());

  protected readonly estado = signal<string>('');
  protected readonly columnas = ['cliente', 'vehiculo', 'fechas', 'estado', 'total', 'acciones'];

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
    this.vehiculosService
      .listar(0, 200)
      .subscribe((res) => this.vehiculos.set(new Map(res.content.map((v) => [v.id, v]))));
    this.buscar();
  }

  buscar(): void {
    this.store.dispatch(AlquileresActions.load({ page: 0, size: 20, estado: this.estado() || undefined }));
  }

  nombreCliente(id: string): string {
    const c = this.clientes().get(id);
    return c ? `${c.nombre} ${c.apellido}` : id.slice(0, 8);
  }

  placaVehiculo(id: string): string {
    const v = this.vehiculos().get(id);
    return v ? `${v.placa} (${v.marca} ${v.modelo})` : id.slice(0, 8);
  }

  nueva(): void {
    const ref = this.dialog.open(ReservaForm, { width: '480px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.store.dispatch(AlquileresActions.create({ req }));
      }
    });
  }
}
