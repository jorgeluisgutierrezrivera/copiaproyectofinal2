import { DecimalPipe } from '@angular/common';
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
import { Inmueble } from '../../core/models/inmueble.model';
import { InmueblesService } from './data/inmuebles.service';
import { InmuebleForm } from './inmueble-form';
import { InmueblesActions } from './state/inmuebles.actions';
import { inmueblesFeature } from './state/inmuebles.reducer';

@Component({
  selector: 'app-inmuebles',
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
    MatInputModule,
    MatSelectModule,
  ],
  templateUrl: './inmuebles.html',
  styleUrl: './inmuebles.scss',
})
export class Inmuebles implements OnInit {
  private readonly store = inject(Store);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly service = inject(InmueblesService);

  protected readonly items = this.store.selectSignal(inmueblesFeature.selectItems);
  protected readonly tipos = this.store.selectSignal(inmueblesFeature.selectTipos);
  protected readonly loading = this.store.selectSignal(inmueblesFeature.selectLoading);
  private readonly error = this.store.selectSignal(inmueblesFeature.selectError);

  protected readonly q = signal('');
  protected readonly estado = signal<string>('');
  protected readonly tipoId = signal<string>('');
  protected readonly ciudad = signal<string>('');
  protected readonly columnas = ['nombre', 'tipo', 'ciudad', 'precio', 'estado', 'acciones'];

  constructor() {
    effect(() => {
      const err = this.error();
      if (err) {
        this.snackBar.open(err, 'Cerrar', { duration: 4000 });
      }
    });
  }

  ngOnInit(): void {
    this.store.dispatch(InmueblesActions.loadTipos({}));
    this.buscar();
  }

  buscar(): void {
    this.store.dispatch(
      InmueblesActions.load({
        page: 0,
        size: 20,
        estado: this.estado() || undefined,
        tipoId: this.tipoId() || undefined,
        ciudad: this.ciudad() || undefined,
        q: this.q() || undefined,
      }),
    );
  }

  nombreTipo(id: string): string {
    return this.tipos().find((t) => t.id === id)?.nombre ?? '';
  }

  nuevo(): void {
    const ref = this.dialog.open(InmuebleForm, { data: { tipos: this.tipos() }, width: '640px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.store.dispatch(InmueblesActions.create({ req }));
      }
    });
  }

  editar(i: Inmueble): void {
    // Cargar el detalle completo (la fila de la lista no trae todos los atributos).
    this.service.obtener(i.id).subscribe((detalle) => {
      const ref = this.dialog.open(InmuebleForm, {
        data: { inmueble: detalle, tipos: this.tipos() },
        width: '640px',
      });
      ref.afterClosed().subscribe((req) => {
        if (req) {
          this.store.dispatch(InmueblesActions.update({ id: i.id, req }));
        }
      });
    });
  }

  darDeBaja(i: Inmueble): void {
    if (confirm(`¿Dar de baja el inmueble ${i.nombre}?`)) {
      this.store.dispatch(InmueblesActions.darBaja({ id: i.id }));
    }
  }
}
