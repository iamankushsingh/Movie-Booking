import { Routes } from '@angular/router';
import { LandingComponent } from './components/landing/landing.component';
import { MovieListComponent } from './components/movie-list/movie-list.component';
import { BookTicketComponent } from './components/book-ticket/book-ticket.component';
import { AdminComponent } from './components/admin/admin.component';
import { UserDashboardComponent } from './components/user-dashboard/user-dashboard.component';
import { AdminDashboardComponent } from './components/admin-dashboard/admin-dashboard.component';
import { ProfileComponent } from './components/profile/profile.component';
import { ChangePasswordComponent } from './components/change-password/change-password.component';
import { TicketHistoryComponent } from './components/ticket-history/ticket-history.component';
import { AuthGuard } from './guards/auth.guard';
import { AdminGuard } from './guards/admin.guard';

export const routes: Routes = [
  { path: '', component: LandingComponent },
  { path: 'user-dashboard', component: UserDashboardComponent, canActivate: [AuthGuard] },
  { path: 'admin-dashboard', component: AdminDashboardComponent, canActivate: [AdminGuard] },
  { path: 'movies', component: MovieListComponent, canActivate: [AuthGuard] },
  { path: 'book/:movieName', component: BookTicketComponent, canActivate: [AuthGuard] },
  { path: 'admin', component: AdminComponent, canActivate: [AdminGuard] },
  { path: 'profile', component: ProfileComponent, canActivate: [AuthGuard] },
  { path: 'change-password', component: ChangePasswordComponent, canActivate: [AuthGuard] },
  { path: 'ticket-history', component: TicketHistoryComponent, canActivate: [AuthGuard] },
  { path: '**', redirectTo: '' }
];
