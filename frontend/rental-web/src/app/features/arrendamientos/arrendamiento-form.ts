import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ArrendamientoRequest } from '../../core/models/arrendamiento.model';
import { Cliente } from '../../core/models/cliente.model';
import { Inmueble } from '../../core/models/inmueble.model';
import { ClientesService } from '../clientes/data/clientes.service';
import { InmueblesService } from '../inmuebles/data/inmuebles.service';

@Component({
  selector: 'app-arrendamiento-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  template: `
    <h2 mat-dialog-title>Nuevo arrendamiento</h2>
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
          <mat-label>Inmueble (disponible)</mat-label>
          <mat-select formControlName="inmuebleId">
            @for (i of inmuebles(); track i.id) {
              <mat-option [value]="i.id">{{ i.nombre }} — {{ i.ciudad }} ({{ i.precioMes }})</mat-option>
            }
          </mat-select>
          @if (form.controls.inmuebleId.hasError('required')) {
            <mat-error>El inmueble es requerido</mat-error>
          }
        </mat-form-field>

        <div class="row">
          <mat-form-field appearance="outline">
            <mat-label>Fecha inicio</mat-label>
            <input matInput type="date" formControlName="fechaInicio" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Fecha fin</mat-label>
            <input matInput type="date" formControlName="fechaFin" />
          </mat-form-field>
        </div>

        <div class="row">
          <mat-form-field appearance="outline">
            <mat-label>Día de cobro (1–28)</mat-label>
            <input matInput type="number" formControlName="diaCobro" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Depósito</mat-label>
            <input matInput type="number" formControlName="depositoPagado" />
          </mat-form-field>
        </div>

        <mat-form-field appearance="outline">
          <mat-label>Canon mensual (opcional, por defecto el del inmueble)</mat-label>
          <input matInput type="number" formControlName="canonMensual" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Observaciones</mat-label>
          <input matInput formControlName="observaciones" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Crear</button>
    </mat-dialog-actions>
  `,
  styles: [
    `.col { display: flex; flex-direction: column; gap: 4px; min-width: 460px; margin-top: 8px; }
     .row { display: flex; gap: 12px; }
     .row mat-form-field { flex: 1; }
     mat-form-field { width: 100%; }`,
  ],
})
export class ArrendamientoForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<ArrendamientoForm>);
  private readonly clientesService = inject(ClientesService);
  private readonly inmueblesService = inject(InmueblesService);

  protected readonly clientes = signal<Cliente[]>([]);
  protected readonly inmuebles = signal<Inmueble[]>([]);

  protected readonly form = this.fb.nonNullable.group({
    clienteId: ['', [Validators.required]],
    inmuebleId: ['', [Validators.required]],
    fechaInicio: ['', [Validators.required]],
    fechaFin: ['', [Validators.required]],
    diaCobro: [1, [Validators.min(1), Validators.max(28)]],
    depositoPagado: [null as number | null],
    canonMensual: [null as number | null],
    observaciones: [''],
  });

  ngOnInit(): void {
    this.clientesService.listar(0, 100, 'activo').subscribe((res) => this.clientes.set(res.content));
    this.inmueblesService.listar(0, 100, 'disponible').subscribe((res) => this.inmuebles.set(res.content));
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: ArrendamientoRequest = {
      clienteId: raw.clienteId,
      inmuebleId: raw.inmuebleId,
      fechaInicio: raw.fechaInicio,
      fechaFin: raw.fechaFin,
      diaCobro: raw.diaCobro,
      depositoPagado: raw.depositoPagado ?? undefined,
      canonMensual: raw.canonMensual ?? undefined,
      observaciones: raw.observaciones || undefined,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
