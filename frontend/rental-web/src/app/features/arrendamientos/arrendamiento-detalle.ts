import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HasPermisoDirective } from '../../core/auth/has-permiso.directive';
import {
  ArrendamientoDetalle as ArrendamientoDetalleModel,
  CargoAdicional,
  Contrato,
  Cuota,
  Inspeccion,
} from '../../core/models/arrendamiento.model';
import { ArrendamientosService } from './data/arrendamientos.service';
import { CargoForm } from './cargo-form';
import { InspeccionForm } from './inspeccion-form';

@Component({
  selector: 'app-arrendamiento-detalle',
  imports: [
    RouterLink,
    DecimalPipe,
    HasPermisoDirective,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
    MatTableModule,
  ],
  templateUrl: './arrendamiento-detalle.html',
  styleUrl: './arrendamiento-detalle.scss',
})
export class ArrendamientoDetalle implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(ArrendamientosService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly arrendamiento = signal<ArrendamientoDetalleModel | null>(null);
  protected readonly cuotas = signal<Cuota[]>([]);
  protected readonly cargos = signal<CargoAdicional[]>([]);
  protected readonly contrato = signal<Contrato | null>(null);
  protected readonly inspecciones = signal<Inspeccion[]>([]);
  protected readonly columnasCuotas = ['periodo', 'vencimiento', 'monto', 'mora', 'estado', 'acciones'];
  private id = '';

  protected readonly esVigente = computed(() => {
    const e = this.arrendamiento()?.estado;
    return e === 'activo' || e === 'en_mora';
  });

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id') ?? '';
    this.cargar();
  }

  private cargar(): void {
    if (!this.id) {
      return;
    }
    this.service.obtener(this.id).subscribe((a) => this.arrendamiento.set(a));
    this.service.listarCuotas(this.id).subscribe((c) => this.cuotas.set(c));
    this.service.listarCargos(this.id).subscribe((c) => this.cargos.set(c));
    this.service.listarInspecciones(this.id).subscribe((i) => this.inspecciones.set(i));
    this.service.obtenerContrato(this.id).subscribe({
      next: (c) => this.contrato.set(c),
      error: () => this.contrato.set(null),
    });
  }

  private onError(e: { error?: { error?: string } }): void {
    this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 });
  }

  pagarCuota(c: Cuota): void {
    this.service.pagarCuota(c.id).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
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

  registrarInspeccion(): void {
    const ref = this.dialog.open(InspeccionForm, { width: '420px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service
          .registrarInspeccion(this.id, req)
          .subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
      }
    });
  }

  finalizar(): void {
    const motivo = prompt('Motivo de finalización (opcional):') ?? undefined;
    this.service.finalizar(this.id, motivo).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }

  cancelar(): void {
    const motivo = prompt('Motivo de cancelación (opcional):') ?? undefined;
    this.service.cancelar(this.id, motivo).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }
}
