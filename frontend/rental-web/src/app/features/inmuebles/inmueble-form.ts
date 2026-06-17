import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { InmuebleDetalle, InmuebleRequest, TipoInmueble } from '../../core/models/inmueble.model';

export interface InmuebleFormData {
  inmueble?: InmuebleDetalle;
  tipos: TipoInmueble[];
}

@Component({
  selector: 'app-inmueble-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatCheckboxModule,
    MatButtonModule,
  ],
  templateUrl: './inmueble-form.html',
  styleUrl: './inmueble-form.scss',
})
export class InmuebleForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<InmuebleForm>);
  protected readonly data = inject<InmuebleFormData>(MAT_DIALOG_DATA);
  protected readonly esEdicion = !!this.data?.inmueble;
  protected readonly tipos = this.data?.tipos ?? [];

  private readonly i = this.data?.inmueble;
  protected readonly form = this.fb.nonNullable.group({
    tipoId: [this.i?.tipoId ?? '', [Validators.required]],
    nombre: [this.i?.nombre ?? '', [Validators.required, Validators.maxLength(150)]],
    direccion: [this.i?.direccion ?? '', [Validators.required]],
    ciudad: [this.i?.ciudad ?? '', [Validators.required, Validators.maxLength(100)]],
    departamento: [this.i?.departamento ?? ''],
    precioMes: [this.i?.precioMes ?? 0, [Validators.required, Validators.min(0.01)]],
    depositoGarantia: [this.i?.depositoGarantia ?? 0],
    mesesDeposito: [this.i?.mesesDeposito ?? 1],
    habitaciones: [this.i?.habitaciones ?? 0],
    banos: [this.i?.banos ?? 0],
    parqueos: [this.i?.parqueos ?? 0],
    areaM2: [this.i?.areaM2 ?? null as number | null],
    amoblado: [this.i?.amoblado ?? false],
    propietarioNombre: [this.i?.propietarioNombre ?? ''],
    propietarioContacto: [this.i?.propietarioContacto ?? ''],
    descripcion: [this.i?.descripcion ?? ''],
    imagenPrincipalUrl: [this.i?.imagenPrincipalUrl ?? ''],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: InmuebleRequest = {
      ...raw,
      departamento: raw.departamento || undefined,
      areaM2: raw.areaM2 ?? undefined,
      propietarioNombre: raw.propietarioNombre || undefined,
      propietarioContacto: raw.propietarioContacto || undefined,
      descripcion: raw.descripcion || undefined,
      imagenPrincipalUrl: raw.imagenPrincipalUrl || undefined,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
