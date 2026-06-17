import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import {
  CategoriaVehiculo,
  VehiculoDetalle,
  VehiculoRequest,
} from '../../core/models/vehiculo.model';

export interface VehiculoFormData {
  vehiculo?: VehiculoDetalle;
  categorias: CategoriaVehiculo[];
}

@Component({
  selector: 'app-vehiculo-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  templateUrl: './vehiculo-form.html',
  styleUrl: './vehiculo-form.scss',
})
export class VehiculoForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<VehiculoForm>);
  protected readonly data = inject<VehiculoFormData>(MAT_DIALOG_DATA);
  protected readonly esEdicion = !!this.data?.vehiculo;
  protected readonly categorias = this.data?.categorias ?? [];

  private readonly v = this.data?.vehiculo;
  protected readonly form = this.fb.nonNullable.group({
    categoriaId: [this.v?.categoriaId ?? '', [Validators.required]],
    marca: [this.v?.marca ?? '', [Validators.required, Validators.maxLength(60)]],
    modelo: [this.v?.modelo ?? '', [Validators.required, Validators.maxLength(60)]],
    anio: [this.v?.anio ?? new Date().getFullYear(), [Validators.required, Validators.min(1950), Validators.max(2100)]],
    placa: [this.v?.placa ?? '', [Validators.required, Validators.maxLength(20)]],
    color: [this.v?.color ?? ''],
    nroChasis: [this.v?.nroChasis ?? ''],
    tipoCombustible: [this.v?.tipoCombustible ?? ''],
    ubicacionActual: [this.v?.ubicacionActual ?? ''],
    imagenPrincipalUrl: [this.v?.imagenPrincipalUrl ?? ''],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.getRawValue() as VehiculoRequest);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
