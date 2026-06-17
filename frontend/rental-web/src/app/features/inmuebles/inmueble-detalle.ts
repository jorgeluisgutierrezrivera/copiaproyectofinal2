import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HasPermisoDirective } from '../../core/auth/has-permiso.directive';
import {
  CaracteristicaInmueble,
  ImagenInmueble,
  InmuebleDetalle as InmuebleDetalleModel,
  MantenimientoInmueble,
} from '../../core/models/inmueble.model';
import { CaracteristicaForm } from './caracteristica-form';
import { InmueblesService } from './data/inmuebles.service';
import { ImagenForm } from './imagen-form';
import { MantenimientoForm } from './mantenimiento-form';

@Component({
  selector: 'app-inmueble-detalle',
  imports: [
    RouterLink,
    DecimalPipe,
    HasPermisoDirective,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
  ],
  templateUrl: './inmueble-detalle.html',
  styleUrl: './inmueble-detalle.scss',
})
export class InmuebleDetalle implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(InmueblesService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly inmueble = signal<InmuebleDetalleModel | null>(null);
  protected readonly imagenes = signal<ImagenInmueble[]>([]);
  protected readonly caracteristicas = signal<CaracteristicaInmueble[]>([]);
  protected readonly mantenimientos = signal<MantenimientoInmueble[]>([]);
  private id = '';

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id') ?? '';
    this.cargar();
  }

  private cargar(): void {
    if (!this.id) {
      return;
    }
    this.service.obtener(this.id).subscribe((i) => this.inmueble.set(i));
    this.service.listarImagenes(this.id).subscribe((i) => this.imagenes.set(i));
    this.service.listarCaracteristicas(this.id).subscribe((c) => this.caracteristicas.set(c));
    this.service.listarMantenimientos(this.id).subscribe((m) => this.mantenimientos.set(m));
  }

  private onError(e: { error?: { error?: string } }): void {
    this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 });
  }

  agregarImagen(): void {
    const ref = this.dialog.open(ImagenForm, { width: '440px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service.agregarImagen(this.id, req).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
      }
    });
  }

  agregarCaracteristica(): void {
    const ref = this.dialog.open(CaracteristicaForm, { width: '440px' });
    ref.afterClosed().subscribe((caracteristica) => {
      if (caracteristica) {
        this.service.agregarCaracteristica(this.id, caracteristica).subscribe({
          next: () => this.cargar(),
          error: (e) => this.onError(e),
        });
      }
    });
  }

  eliminarCaracteristica(c: CaracteristicaInmueble): void {
    this.service.eliminarCaracteristica(c.id).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }

  registrarMantenimiento(): void {
    const ref = this.dialog.open(MantenimientoForm, { width: '440px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service.abrirMantenimiento(this.id, req).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
      }
    });
  }

  cerrarMantenimiento(m: MantenimientoInmueble): void {
    const hoy = new Date().toISOString().substring(0, 10);
    this.service.cerrarMantenimiento(m.id, hoy).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }
}
