import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Cliente } from '../../core/models/cliente.model';
import { MetodoPago, PagoRequest, TipoOrigenPago, TipoPago } from '../../core/models/pago.model';
import { ClientesService } from '../clientes/data/clientes.service';

@Component({
  selector: 'app-pago-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  template: `
    <h2 mat-dialog-title>Registrar pago</h2>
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

        <div class="row">
          <mat-form-field appearance="outline">
            <mat-label>Origen</mat-label>
            <mat-select formControlName="tipoOrigen">
              <mat-option value="alquiler_vehiculo">Alquiler de vehículo</mat-option>
              <mat-option value="arrendamiento_inmueble">Arrendamiento de inmueble</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Tipo de pago</mat-label>
            <mat-select formControlName="tipoPago">
              <mat-option value="anticipo">Anticipo</mat-option>
              <mat-option value="saldo">Saldo</mat-option>
              <mat-option value="deposito">Depósito</mat-option>
              <mat-option value="cuota">Cuota</mat-option>
              <mat-option value="cargo_extra">Cargo extra</mat-option>
              <mat-option value="devolucion">Devolución</mat-option>
            </mat-select>
          </mat-form-field>
        </div>

        <div class="row">
          <mat-form-field appearance="outline">
            <mat-label>Método</mat-label>
            <mat-select formControlName="metodoPago">
              <mat-option value="efectivo">Efectivo</mat-option>
              <mat-option value="transferencia">Transferencia</mat-option>
              <mat-option value="tarjeta">Tarjeta</mat-option>
              <mat-option value="qr">QR</mat-option>
              <mat-option value="otro">Otro</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Monto</mat-label>
            <input matInput type="number" step="0.01" formControlName="monto" />
            @if (form.controls.monto.hasError('required')) {
              <mat-error>El monto es requerido</mat-error>
            }
          </mat-form-field>
        </div>

        <mat-form-field appearance="outline">
          <mat-label>Referencia (id de cuota / arrendamiento / alquiler)</mat-label>
          <input matInput formControlName="referenciaId" placeholder="UUID" />
          @if (form.controls.referenciaId.hasError('required')) {
            <mat-error>La referencia es requerida</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Referencia externa (comprobante)</mat-label>
          <input matInput formControlName="referenciaExterna" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Notas</mat-label>
          <input matInput formControlName="notas" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Registrar</button>
    </mat-dialog-actions>
  `,
  styles: [
    `.col { display: flex; flex-direction: column; gap: 4px; min-width: 460px; margin-top: 8px; }
     .row { display: flex; gap: 12px; }
     .row mat-form-field { flex: 1; }
     mat-form-field { width: 100%; }`,
  ],
})
export class PagoForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<PagoForm>);
  private readonly clientesService = inject(ClientesService);

  protected readonly clientes = signal<Cliente[]>([]);

  protected readonly form = this.fb.nonNullable.group({
    clienteId: ['', [Validators.required]],
    tipoOrigen: ['arrendamiento_inmueble' as TipoOrigenPago, [Validators.required]],
    tipoPago: ['cuota' as TipoPago, [Validators.required]],
    metodoPago: ['efectivo' as MetodoPago, [Validators.required]],
    monto: [null as number | null, [Validators.required]],
    referenciaId: ['', [Validators.required]],
    referenciaExterna: [''],
    notas: [''],
  });

  ngOnInit(): void {
    this.clientesService.listar(0, 200).subscribe((res) => this.clientes.set(res.content));
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: PagoRequest = {
      clienteId: raw.clienteId,
      tipoOrigen: raw.tipoOrigen,
      tipoPago: raw.tipoPago,
      metodoPago: raw.metodoPago,
      monto: raw.monto as number,
      referenciaId: raw.referenciaId,
      referenciaExterna: raw.referenciaExterna || undefined,
      notas: raw.notas || undefined,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
