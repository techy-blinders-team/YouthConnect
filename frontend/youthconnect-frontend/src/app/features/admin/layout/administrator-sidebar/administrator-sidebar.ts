import { Component, EventEmitter, Output, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '@core/services/auth.service';
import { SessionService } from '@core/services/session.service';

@Component({
  selector: 'app-administrator-sidebar',
  imports: [RouterLink],
  templateUrl: './administrator-sidebar.html',
  styleUrl: './administrator-sidebar.scss',
})
export class AdministratorSidebar {
  @Output() navigate = new EventEmitter<void>();

  router = inject(Router);
  authService = inject(AuthService);
  readonly adminEmail = inject(SessionService).adminEmail;

  isRouteActive(path: string): boolean {
    return this.router.url === path;
  }

  handleNavigation(): void {
    this.navigate.emit();
  }

  logout(): void {
    this.authService.logout();
  }
}
