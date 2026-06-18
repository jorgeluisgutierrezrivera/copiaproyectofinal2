import { Component, OnInit, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { DashboardResumen } from '../../core/models/dashboard.model';
import { DashboardService } from './data/dashboard.service';

@Component({
  selector: 'app-dashboard',
  imports: [MatCardModule, MatIconModule, MatProgressBarModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard implements OnInit {
  private readonly service = inject(DashboardService);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly resumen = signal<DashboardResumen | null>(null);
  protected readonly loading = signal(true);

  ngOnInit(): void {
    this.service.resumen().subscribe({
      next: (r) => {
        this.resumen.set(r);
        this.loading.set(false);
      },
      error: (e) => {
        this.loading.set(false);
        this.snackBar.open(e?.error?.error ?? 'Error al cargar el dashboard', 'Cerrar', { duration: 4000 });
      },
    });
  }

  /** Porcentaje para la barra de disponibilidad (0–100). */
  pct(parte: number, total: number): number {
    return total > 0 ? Math.round((parte / total) * 100) : 0;
  }
}
