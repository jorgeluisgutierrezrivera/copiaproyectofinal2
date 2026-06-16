import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { Rol, Usuario, UsuarioUpdate } from '../../core/models/usuario.model';

export interface UsuarioFormData {
  usuario: Usuario;
  roles: Rol[];
}

@Component({
  selector: 'app-usuario-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
    MatButtonModule,
  ],
  templateUrl: './usuario-form.html',
  styleUrl: './usuario-form.scss',
})
export class UsuarioForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<UsuarioForm>);
  protected readonly data = inject<UsuarioFormData>(MAT_DIALOG_DATA);

  protected readonly form = this.fb.nonNullable.group({
    nombre: [this.data.usuario.nombre, [Validators.required, Validators.maxLength(100)]],
    apellido: [this.data.usuario.apellido, [Validators.required, Validators.maxLength(100)]],
    telefono: [this.data.usuario.telefono ?? '', [Validators.maxLength(20)]],
    rolId: [this.data.usuario.rol.id, [Validators.required]],
    activo: [this.data.usuario.activo],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const cambios: UsuarioUpdate = this.form.getRawValue();
    this.dialogRef.close(cambios);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
