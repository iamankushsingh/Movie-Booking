import { Component } from '@angular/core';
import { RouterOutlet, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { NavbarComponent } from './components/navbar/navbar.component';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NavbarComponent, CommonModule],
  template: `
    <div class="container" *ngIf="showNavbar()">
      <app-navbar></app-navbar>
    </div>
    <router-outlet></router-outlet>
  `
})
export class AppComponent {
  title = 'Movie Booking System';

  constructor(private authService: AuthService, private router: Router) {}

  showNavbar(): boolean {
    // Don't show navbar on landing page
    return this.router.url !== '/';
  }
}
