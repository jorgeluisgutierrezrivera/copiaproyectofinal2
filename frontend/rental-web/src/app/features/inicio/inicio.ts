import { Component, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { KeycloakService } from '../../core/auth/keycloak.service';

@Component({
  selector: 'app-inicio',
  imports: [MatCardModule, MatChipsModule, MatIconModule],
  templateUrl: './inicio.html',
  styleUrl: './inicio.scss',
})
export class Inicio {
  private readonly keycloak = inject(KeycloakService);
  protected readonly fullName = this.keycloak.fullName;
  protected readonly username = this.keycloak.username;
  protected readonly roles = this.keycloak.roles;
}
