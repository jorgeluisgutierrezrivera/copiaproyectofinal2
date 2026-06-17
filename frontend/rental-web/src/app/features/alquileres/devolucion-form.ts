import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { DevolucionRequest } from '../../core/models/alquiler.model';

@Component({
  selector: 'app-devolucion-form',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Completar (devolución)</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="col">
        <mat-form-field appearance="outline">
          <mat-label>Km de retorno</mat-label>
          <input matInput type="number" formControlName="kmRetorno" />
          @if (form.controls.kmRetorno.hasError('required')) {
            <mat-error>El km de retorno es requerido</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Combustible retorno (0–1)</mat-label>
          <input matInput type="number" step="0.1" formControlName="combustibleRetorno" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Fecha fin real</mat-label>
          <input matInput type="date" formControlName="fechaFinReal" />
          @if (form.controls.fechaFinReal.hasError('required')) {
            <mat-error>La fecha de fin real es requerida</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Lugar de devolución</mat-label>
          <input matInput formControlName="lugarDevolucion" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Completar</button>
    </mat-dialog-actions>
  `,
  styles: [`.col { display: flex; flex-direction: column; gap: 4px; min-width: 360px; margin-top: 8px; } mat-form-field { width: 100%; }`],
})
export class DevolucionForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<DevolucionForm>);
  private readonly data = inject<{ kmSalida?: number; fechaFinPrevista?: string }>(MAT_DIALOG_DATA, { optional: true });

  protected readonly form = this.fb.nonNullable.group({
    kmRetorno: [this.data?.kmSalida ?? 0, [Validators.required, Validators.min(0)]],
    combustibleRetorno: [null as number | null],
    fechaFinReal: [this.data?.fechaFinPrevista ?? '', [Validators.required]],
    lugarDevolucion: [''],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: DevolucionRequest = {
      kmRetorno: raw.kmRetorno,
      combustibleRetorno: raw.combustibleRetorno ?? undefined,
      fechaFinReal: raw.fechaFinReal,
      lugarDevolucion: raw.lugarDevolucion || undefined,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
