import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSnackBar } from '@angular/material/snack-bar';
import { HasPermisoDirective } from '../../core/auth/has-permiso.directive';
import {
  ImagenVehiculo,
  MantenimientoVehiculo,
  VehiculoDetalle as VehiculoDetalleModel,
} from '../../core/models/vehiculo.model';
import { VehiculosService } from './data/vehiculos.service';
import { ImagenForm } from './imagen-form';
import { MantenimientoForm } from './mantenimiento-form';

@Component({
  selector: 'app-vehiculo-detalle',
  imports: [
    RouterLink,
    HasPermisoDirective,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
  ],
  templateUrl: './vehiculo-detalle.html',
  styleUrl: './vehiculo-detalle.scss',
})
export class VehiculoDetalle implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(VehiculosService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly vehiculo = signal<VehiculoDetalleModel | null>(null);
  protected readonly imagenes = signal<ImagenVehiculo[]>([]);
  protected readonly mantenimientos = signal<MantenimientoVehiculo[]>([]);
  private id = '';

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id') ?? '';
    this.cargar();
  }

  private cargar(): void {
    if (!this.id) {
      return;
    }
    this.service.obtener(this.id).subscribe((v) => this.vehiculo.set(v));
    this.service.listarImagenes(this.id).subscribe((i) => this.imagenes.set(i));
    this.service.listarMantenimientos(this.id).subscribe((m) => this.mantenimientos.set(m));
  }

  agregarImagen(): void {
    const ref = this.dialog.open(ImagenForm, { width: '440px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service.agregarImagen(this.id, req).subscribe({
          next: () => this.cargar(),
          error: (e) => this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 }),
        });
      }
    });
  }

  registrarMantenimiento(): void {
    const ref = this.dialog.open(MantenimientoForm, { width: '440px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service.abrirMantenimiento(this.id, req).subscribe({
          next: () => this.cargar(),
          error: (e) => this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 }),
        });
      }
    });
  }

  cerrarMantenimiento(m: MantenimientoVehiculo): void {
    const hoy = new Date().toISOString().substring(0, 10);
    this.service.cerrarMantenimiento(m.id, hoy).subscribe({
      next: () => this.cargar(),
      error: (e) => this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 }),
    });
  }
}
