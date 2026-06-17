import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { CategoriaRequest } from '../../core/models/vehiculo.model';

@Component({
  selector: 'app-categoria-form',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Nueva categoría</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="grid">
        <mat-form-field appearance="outline" class="full">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="nombre" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Precio/día</mat-label>
          <input matInput type="number" formControlName="precioDia" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Depósito</mat-label>
          <input matInput type="number" formControlName="deposito" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Km libre/día</mat-label>
          <input matInput type="number" formControlName="kmLibreDia" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Costo km extra</mat-label>
          <input matInput type="number" formControlName="costoKmExtra" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Pasajeros máx.</mat-label>
          <input matInput type="number" formControlName="pasajerosMax" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Guardar</button>
    </mat-dialog-actions>
  `,
  styles: [`.grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px 16px; width: 460px; max-width: 100%; margin-top: 8px; } mat-form-field { width: 100%; } .full { grid-column: 1 / -1; }`],
})
export class CategoriaForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<CategoriaForm>);

  protected readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required]],
    precioDia: [0, [Validators.required, Validators.min(0.01)]],
    deposito: [0],
    kmLibreDia: [200],
    costoKmExtra: [0],
    pasajerosMax: [5],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.getRawValue() as CategoriaRequest);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
