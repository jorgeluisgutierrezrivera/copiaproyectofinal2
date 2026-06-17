import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ReservaRequest } from '../../core/models/alquiler.model';
import { Cliente } from '../../core/models/cliente.model';
import { Vehiculo } from '../../core/models/vehiculo.model';
import { ClientesService } from '../clientes/data/clientes.service';
import { VehiculosService } from '../vehiculos/data/vehiculos.service';

@Component({
  selector: 'app-reserva-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  template: `
    <h2 mat-dialog-title>Nueva reserva</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="col">
        <mat-form-field appearance="outline">
          <mat-label>Cliente</mat-label>
          <mat-select formControlName="clienteId">
            @for (c of clientes(); track c.id) {
              <mat-option [value]="c.id">{{ c.nombre }} {{ c.apellido }} — {{ c.nroDocumento }}</mat-option>
            }
          </mat-select>
          @if (form.controls.clienteId.hasError('required')) {
            <mat-error>El cliente es requerido</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Vehículo (disponible)</mat-label>
          <mat-select formControlName="vehiculoId">
            @for (v of vehiculos(); track v.id) {
              <mat-option [value]="v.id">{{ v.placa }} — {{ v.marca }} {{ v.modelo }}</mat-option>
            }
          </mat-select>
          @if (form.controls.vehiculoId.hasError('required')) {
            <mat-error>El vehículo es requerido</mat-error>
          }
        </mat-form-field>

        <div class="row">
          <mat-form-field appearance="outline">
            <mat-label>Fecha inicio</mat-label>
            <input matInput type="date" formControlName="fechaInicio" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Fecha fin prevista</mat-label>
            <input matInput type="date" formControlName="fechaFinPrevista" />
          </mat-form-field>
        </div>

        <mat-form-field appearance="outline">
          <mat-label>Depósito cobrado</mat-label>
          <input matInput type="number" formControlName="depositoCobrado" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Lugar de entrega</mat-label>
          <input matInput formControlName="lugarEntrega" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Observaciones</mat-label>
          <input matInput formControlName="observaciones" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Reservar</button>
    </mat-dialog-actions>
  `,
  styles: [
    `.col { display: flex; flex-direction: column; gap: 4px; min-width: 420px; margin-top: 8px; }
     .row { display: flex; gap: 12px; }
     .row mat-form-field { flex: 1; }
     mat-form-field { width: 100%; }`,
  ],
})
export class ReservaForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<ReservaForm>);
  private readonly clientesService = inject(ClientesService);
  private readonly vehiculosService = inject(VehiculosService);

  protected readonly clientes = signal<Cliente[]>([]);
  protected readonly vehiculos = signal<Vehiculo[]>([]);

  protected readonly form = this.fb.nonNullable.group({
    clienteId: ['', [Validators.required]],
    vehiculoId: ['', [Validators.required]],
    fechaInicio: ['', [Validators.required]],
    fechaFinPrevista: ['', [Validators.required]],
    depositoCobrado: [null as number | null],
    lugarEntrega: [''],
    observaciones: [''],
  });

  ngOnInit(): void {
    this.clientesService.listar(0, 100, 'activo').subscribe((res) => this.clientes.set(res.content));
    this.vehiculosService.listar(0, 100, 'disponible').subscribe((res) => this.vehiculos.set(res.content));
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: ReservaRequest = {
      clienteId: raw.clienteId,
      vehiculoId: raw.vehiculoId,
      fechaInicio: raw.fechaInicio,
      fechaFinPrevista: raw.fechaFinPrevista,
      depositoCobrado: raw.depositoCobrado ?? undefined,
      lugarEntrega: raw.lugarEntrega || undefined,
      observaciones: raw.observaciones || undefined,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
