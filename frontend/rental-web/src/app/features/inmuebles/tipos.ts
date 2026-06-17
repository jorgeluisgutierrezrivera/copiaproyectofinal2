import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { TipoInmueble } from '../../core/models/inmueble.model';
import { InmueblesService } from './data/inmuebles.service';
import { TipoForm } from './tipo-form';

@Component({
  selector: 'app-inmueble-tipos',
  imports: [RouterLink, MatTableModule, MatButtonModule, MatIconModule],
  templateUrl: './tipos.html',
  styleUrl: './tipos.scss',
})
export class Tipos implements OnInit {
  private readonly service = inject(InmueblesService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly tipos = signal<TipoInmueble[]>([]);
  protected readonly columnas = ['nombre', 'descripcion', 'activo'];

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.service.listarTipos().subscribe((t) => this.tipos.set(t));
  }

  nuevo(): void {
    const ref = this.dialog.open(TipoForm, { width: '440px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service.crearTipo(req).subscribe({
          next: () => this.cargar(),
          error: (e) => this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 }),
        });
      }
    });
  }
}
