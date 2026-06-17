import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HasPermisoDirective } from '../../core/auth/has-permiso.directive';
import { AlquilerDetalle as AlquilerDetalleModel, CargoAdicional, Contrato } from '../../core/models/alquiler.model';
import { AlquileresService } from './data/alquileres.service';
import { CargoForm } from './cargo-form';
import { DevolucionForm } from './devolucion-form';
import { EntregaForm } from './entrega-form';

@Component({
  selector: 'app-alquiler-detalle',
  imports: [
    RouterLink,
    DecimalPipe,
    HasPermisoDirective,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
  ],
  templateUrl: './alquiler-detalle.html',
  styleUrl: './alquiler-detalle.scss',
})
export class AlquilerDetalle implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(AlquileresService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly alquiler = signal<AlquilerDetalleModel | null>(null);
  protected readonly cargos = signal<CargoAdicional[]>([]);
  protected readonly contrato = signal<Contrato | null>(null);
  private id = '';

  protected readonly esReservado = computed(() => this.alquiler()?.estado === 'reservado');
  protected readonly esActivo = computed(() => this.alquiler()?.estado === 'activo');
  protected readonly puedeCargo = computed(() => {
    const e = this.alquiler()?.estado;
    return e === 'reservado' || e === 'activo';
  });

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id') ?? '';
    this.cargar();
  }

  private cargar(): void {
    if (!this.id) {
      return;
    }
    this.service.obtener(this.id).subscribe((a) => this.alquiler.set(a));
    this.service.listarCargos(this.id).subscribe((c) => this.cargos.set(c));
    this.service.obtenerContrato(this.id).subscribe({
      next: (c) => this.contrato.set(c),
      error: () => this.contrato.set(null),
    });
  }

  private onError(e: { error?: { error?: string } }): void {
    this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 });
  }

  entregar(): void {
    const ref = this.dialog.open(EntregaForm, { width: '420px', data: { kmActual: 0 } });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service.entregar(this.id, req).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
      }
    });
  }

  completar(): void {
    const a = this.alquiler();
    const ref = this.dialog.open(DevolucionForm, {
      width: '420px',
      data: { kmSalida: a?.kmSalida, fechaFinPrevista: a?.fechaFinPrevista },
    });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service.completar(this.id, req).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
      }
    });
  }

  cancelar(): void {
    const motivo = prompt('Motivo de cancelación (opcional):') ?? undefined;
    this.service.cancelar(this.id, motivo).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }

  agregarCargo(): void {
    const ref = this.dialog.open(CargoForm, { width: '420px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service.agregarCargo(this.id, req).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
      }
    });
  }

  generarContrato(): void {
    this.service.generarContrato(this.id).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }
}
