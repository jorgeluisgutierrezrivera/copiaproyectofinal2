import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MantenimientoRequest } from '../../core/models/inmueble.model';

@Component({
  selector: 'app-inmueble-mantenimiento-form',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Registrar mantenimiento</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="col">
        <mat-form-field appearance="outline">
          <mat-label>Descripción</mat-label>
          <input matInput formControlName="descripcion" />
          @if (form.controls.descripcion.hasError('required')) {
            <mat-error>La descripción es requerida</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Tipo</mat-label>
          <input matInput formControlName="tipo" placeholder="Plomería, pintura…" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Fecha de solicitud</mat-label>
          <input matInput type="date" formControlName="fechaSolicitud" />
          @if (form.controls.fechaSolicitud.hasError('required')) {
            <mat-error>La fecha es requerida</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Proveedor</mat-label>
          <input matInput formControlName="proveedor" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Registrar</button>
    </mat-dialog-actions>
  `,
  styles: [`.col { display: flex; flex-direction: column; gap: 4px; min-width: 360px; margin-top: 8px; } mat-form-field { width: 100%; }`],
})
export class MantenimientoForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<MantenimientoForm>);

  protected readonly form = this.fb.nonNullable.group({
    descripcion: ['', [Validators.required]],
    tipo: [''],
    fechaSolicitud: [new Date().toISOString().substring(0, 10), [Validators.required]],
    proveedor: [''],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: MantenimientoRequest = {
      descripcion: raw.descripcion,
      tipo: raw.tipo || undefined,
      fechaSolicitud: raw.fechaSolicitud,
      proveedor: raw.proveedor || undefined,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
