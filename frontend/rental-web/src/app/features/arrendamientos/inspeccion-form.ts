import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { InspeccionRequest, TipoInspeccion } from '../../core/models/arrendamiento.model';

@Component({
  selector: 'app-inspeccion-form',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Registrar inspección</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="col">
        <mat-form-field appearance="outline">
          <mat-label>Tipo</mat-label>
          <mat-select formControlName="tipo">
            <mat-option value="entrada">Entrada</mat-option>
            <mat-option value="salida">Salida</mat-option>
            <mat-option value="rutina">Rutina</mat-option>
          </mat-select>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Fecha</mat-label>
          <input matInput type="date" formControlName="fecha" />
          @if (form.controls.fecha.hasError('required')) {
            <mat-error>La fecha es requerida</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Condición general</mat-label>
          <input matInput formControlName="condicionGeneral" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Descripción</mat-label>
          <input matInput formControlName="descripcion" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Observaciones</mat-label>
          <input matInput formControlName="observaciones" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Registrar</button>
    </mat-dialog-actions>
  `,
  styles: [`.col { display: flex; flex-direction: column; gap: 4px; min-width: 380px; margin-top: 8px; } mat-form-field { width: 100%; }`],
})
export class InspeccionForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<InspeccionForm>);

  protected readonly form = this.fb.nonNullable.group({
    tipo: ['entrada' as TipoInspeccion, [Validators.required]],
    fecha: ['', [Validators.required]],
    condicionGeneral: [''],
    descripcion: [''],
    observaciones: [''],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: InspeccionRequest = {
      tipo: raw.tipo,
      fecha: raw.fecha,
      condicionGeneral: raw.condicionGeneral || undefined,
      descripcion: raw.descripcion || undefined,
      observaciones: raw.observaciones || undefined,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
