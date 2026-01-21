import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';
import { AdminComponent } from '../admin/admin.component';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [RouterModule, AdminComponent],
  template: `
    <div class="welcome-banner">
      <h1>Admin Dashboard</h1>
      <p>Manage movies and ticket statuses</p>
    </div>
    <app-admin></app-admin>
  `
})
export class AdminDashboardComponent {
}
