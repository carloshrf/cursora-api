import { Component, inject } from '@angular/core';
import { AsyncPipe } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '@auth0/auth0-angular';
import { AuthMeService } from '../../services/auth-me.service';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet, AsyncPipe],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.css',
})
export class MainLayoutComponent {
  constructor() {
    this.authMeService.user$.subscribe({
      next: (user) => {
        this.permissions = user.permissions ?? [];
      },
      error: (error) => {
        console.error('Erro ao carregar permissões:', error);
      },
    });
  }

  private readonly auth = inject(AuthService);
  private readonly authMeService = inject(AuthMeService);

  permissions: string[] = [];

  hasPermission(permission: string): boolean {
    return this.permissions.includes(permission);
  }

  readonly isAuthenticated$ = this.auth.isAuthenticated$;
  readonly user$ = this.auth.user$;

  isMenuOpen = false;

  toggleMenu(): void {
    this.isMenuOpen = !this.isMenuOpen;
  }

  closeMenu(): void {
    this.isMenuOpen = false;
  }

  login(): void {
    this.auth.loginWithRedirect();
  }

  logout(): void {
    this.auth.logout({
      logoutParams: {
        returnTo: window.location.origin,
      },
    });
  }
}
