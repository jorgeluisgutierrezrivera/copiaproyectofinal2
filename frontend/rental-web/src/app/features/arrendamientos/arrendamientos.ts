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
import { Inmueble } from '../../core/models/inmueble.model';
import { ClientesService } from '../clientes/data/clientes.service';
import { InmueblesService } from '../inmuebles/data/inmuebles.service';
import { ArrendamientoForm } from './arrendamiento-form';
import { ArrendamientosActions } from './state/arrendamientos.actions';
import { arrendamientosFeature } from './state/arrendamientos.reducer';

@Component({
  selector: 'app-arrendamientos',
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
  templateUrl: './arrendamientos.html',
  styleUrl: './arrendamientos.scss',
})
export class Arrendamientos implements OnInit {
  private readonly store = inject(Store);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly clientesService = inject(ClientesService);
  private readonly inmueblesService = inject(InmueblesService);

  protected readonly items = this.store.selectSignal(arrendamientosFeature.selectItems);
  protected readonly loading = this.store.selectSignal(arrendamientosFeature.selectLoading);
  private readonly error = this.store.selectSignal(arrendamientosFeature.selectError);

  protected readonly clientes = signal<Map<string, Cliente>>(new Map());
  protected readonly inmuebles = signal<Map<string, Inmueble>>(new Map());

  protected readonly estado = signal<string>('');
  protected readonly columnas = ['cliente', 'inmueble', 'periodo', 'canon', 'estado', 'acciones'];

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
    this.inmueblesService
      .listar(0, 200)
      .subscribe((res) => this.inmuebles.set(new Map(res.content.map((i) => [i.id, i]))));
    this.buscar();
  }

  buscar(): void {
    this.store.dispatch(ArrendamientosActions.load({ page: 0, size: 20, estado: this.estado() || undefined }));
  }

  nombreCliente(id: string): string {
    const c = this.clientes().get(id);
    return c ? `${c.nombre} ${c.apellido}` : id.slice(0, 8);
  }

  nombreInmueble(id: string): string {
    const i = this.inmuebles().get(id);
    return i ? `${i.nombre} (${i.ciudad})` : id.slice(0, 8);
  }

  nuevo(): void {
    const ref = this.dialog.open(ArrendamientoForm, { width: '520px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.store.dispatch(ArrendamientosActions.create({ req }));
      }
    });
  }
}
