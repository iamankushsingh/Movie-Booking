import { Component } from '@angular/core';
import { RouterModule, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterModule, CommonModule],
  template: `
    <nav class="navbar" *ngIf="isLoggedIn()">
      <div class="navbar-brand">Movie Booking</div>
      <ul>
        <li><a routerLink="/user-dashboard" routerLinkActive="active" *ngIf="!isAdmin()">Movies</a></li>
        <li><a routerLink="/admin-dashboard" routerLinkActive="active" *ngIf="isAdmin()">Admin Dashboard</a></li>
        <li><a routerLink="/ticket-history" routerLinkActive="active" *ngIf="!isAdmin()">My Tickets</a></li>
        <li class="user-info">
          <div class="user-avatar">{{ getUserInitials() }}</div>
          <div style="display: flex; gap: 10px; flex-wrap: wrap;">
            <a routerLink="/profile" routerLinkActive="active">Profile</a>
            <a routerLink="/change-password" routerLinkActive="active">Change Password</a>
            <a (click)="logout()">Logout</a>
          </div>
        </li>
      </ul>
    </nav>
  `
})
export class NavbarComponent {
  constructor(
    private authService: AuthService,
    private router: Router
  ) { }

  isLoggedIn(): boolean {
    return this.authService.getCurrentUser() !== null;
  }

  isAdmin(): boolean {
    const user = this.authService.getCurrentUser();
    return user?.role === 'ADMIN';
  }

  getUserInitials(): string {
    const user = this.authService.getCurrentUser();
    if (user) {
      return (user.firstName.charAt(0) + user.lastName.charAt(0)).toUpperCase();
    }
    return 'U';
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/']);
  }
}
