import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HasPermisoDirective } from '../../core/auth/has-permiso.directive';
import { PagoDetalle as PagoDetalleModel, Recibo } from '../../core/models/pago.model';
import { PagosService } from './data/pagos.service';

@Component({
  selector: 'app-pago-detalle',
  imports: [RouterLink, DecimalPipe, HasPermisoDirective, MatCardModule, MatButtonModule, MatIconModule],
  templateUrl: './pago-detalle.html',
  styleUrl: './pago-detalle.scss',
})
export class PagoDetalle implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(PagosService);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly pago = signal<PagoDetalleModel | null>(null);
  protected readonly recibo = signal<Recibo | null>(null);
  private id = '';

  protected readonly esProcesado = computed(() => this.pago()?.estado === 'procesado');

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id') ?? '';
    this.cargar();
  }

  private cargar(): void {
    if (!this.id) {
      return;
    }
    this.service.obtener(this.id).subscribe((p) => this.pago.set(p));
    this.service.obtenerRecibo(this.id).subscribe({
      next: (r) => this.recibo.set(r),
      error: () => this.recibo.set(null),
    });
  }

  private onError(e: { error?: { error?: string } }): void {
    this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 });
  }

  anular(): void {
    const motivo = prompt('Motivo de anulación (opcional):') ?? undefined;
    this.service.anular(this.id, motivo).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }

  emitirRecibo(): void {
    this.service.emitirRecibo(this.id).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }
}
