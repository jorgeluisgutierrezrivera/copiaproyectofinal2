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
import { Vehiculo } from '../../core/models/vehiculo.model';
import { VehiculosService } from './data/vehiculos.service';
import { VehiculoForm } from './vehiculo-form';
import { VehiculosActions } from './state/vehiculos.actions';
import { vehiculosFeature } from './state/vehiculos.reducer';

@Component({
  selector: 'app-vehiculos',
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
  templateUrl: './vehiculos.html',
  styleUrl: './vehiculos.scss',
})
export class Vehiculos implements OnInit {
  private readonly store = inject(Store);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly service = inject(VehiculosService);

  protected readonly items = this.store.selectSignal(vehiculosFeature.selectItems);
  protected readonly categorias = this.store.selectSignal(vehiculosFeature.selectCategorias);
  protected readonly loading = this.store.selectSignal(vehiculosFeature.selectLoading);
  private readonly error = this.store.selectSignal(vehiculosFeature.selectError);

  protected readonly q = signal('');
  protected readonly estado = signal<string>('');
  protected readonly categoriaId = signal<string>('');
  protected readonly columnas = ['placa', 'vehiculo', 'categoria', 'estado', 'acciones'];

  constructor() {
    effect(() => {
      const err = this.error();
      if (err) {
        this.snackBar.open(err, 'Cerrar', { duration: 4000 });
      }
    });
  }

  ngOnInit(): void {
    this.store.dispatch(VehiculosActions.loadCategorias({}));
    this.buscar();
  }

  buscar(): void {
    this.store.dispatch(
      VehiculosActions.load({
        page: 0,
        size: 20,
        estado: this.estado() || undefined,
        categoriaId: this.categoriaId() || undefined,
        q: this.q() || undefined,
      }),
    );
  }

  nombreCategoria(id: string): string {
    return this.categorias().find((c) => c.id === id)?.nombre ?? '';
  }

  nuevo(): void {
    const ref = this.dialog.open(VehiculoForm, {
      data: { categorias: this.categorias() },
      width: '560px',
    });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.store.dispatch(VehiculosActions.create({ req }));
      }
    });
  }

  editar(v: Vehiculo): void {
    // Cargar el detalle completo (la fila de la lista no trae chasis/combustible/etc.)
    this.service.obtener(v.id).subscribe((detalle) => {
      const ref = this.dialog.open(VehiculoForm, {
        data: { vehiculo: detalle, categorias: this.categorias() },
        width: '560px',
      });
      ref.afterClosed().subscribe((req) => {
        if (req) {
          this.store.dispatch(VehiculosActions.update({ id: v.id, req }));
        }
      });
    });
  }

  darDeBaja(v: Vehiculo): void {
    if (confirm(`¿Dar de baja el vehículo ${v.placa}?`)) {
      this.store.dispatch(VehiculosActions.darBaja({ id: v.id }));
    }
  }
}
