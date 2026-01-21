import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TicketService } from '../../services/ticket.service';
import { AuthService } from '../../services/auth.service';
import { Ticket } from '../../models/movie.model';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-ticket-history',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="card">
      <div class="card-header">
        <h2>My Booked Tickets</h2>
      </div>

      <div *ngIf="tickets.length === 0 && !isLoading" class="text-center" style="padding: 40px;">
        <p style="font-size: 18px; color: #666;">You haven't booked any tickets yet.</p>
        <a routerLink="/user-dashboard" style="color: #667eea; text-decoration: none; font-weight: 600;">
          Browse Movies →
        </a>
      </div>

      <div *ngIf="tickets.length > 0">
        <table class="table">
          <thead>
            <tr>
              <th>Ticket ID</th>
              <th>Movie Name</th>
              <th>Theatre</th>
              <th>Number of Tickets</th>
              <th>Seat Numbers</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let ticket of tickets">
              <td>{{ ticket.id }}</td>
              <td>{{ ticket.movie.movieName }}</td>
              <td>{{ ticket.movie.theatreName }}</td>
              <td>{{ ticket.numberOfTickets }}</td>
              <td>{{ ticket.seatNumbers }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div *ngIf="isLoading" class="text-center" style="padding: 40px;">
        <p>Loading ticket history...</p>
      </div>

      <div class="alert alert-error" *ngIf="errorMessage">
        {{ errorMessage }}
      </div>
    </div>
  `
})
export class TicketHistoryComponent implements OnInit {
  tickets: Ticket[] = [];
  isLoading: boolean = false;
  errorMessage: string = '';

  constructor(
    private ticketService: TicketService,
    private authService: AuthService
  ) { }

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (!user) {
      window.location.href = '/';
      return;
    }

    this.loadTicketHistory(user.id);
  }

  loadTicketHistory(userId: number): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.ticketService.getTicketsByUser(userId).subscribe({
      next: (response) => {
        this.isLoading = false;
        if (response.success && response.data) {
          this.tickets = response.data;
        }
      },
      error: (error) => {
        this.isLoading = false;
        this.errorMessage = error.error?.message || 'Failed to load ticket history';
        console.error('Error loading ticket history:', error);
      }
    });
  }
}
