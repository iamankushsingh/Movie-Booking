import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MovieService } from '../../services/movie.service';
import { Movie } from '../../models/movie.model';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-user-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  template: `
    <div class="welcome-banner">
      <h1>Welcome, {{ userName }}!</h1>
      <p>Browse and book your favorite movies</p>
    </div>

    <div class="card">
      <div class="card-header">
        <h2>Available Movies</h2>
      </div>
      
      <div class="form-group">
        <input type="text" [(ngModel)]="searchTerm" placeholder="Search movies..." (input)="searchMovies()" 
               style="width: 100%; padding: 12px; border-radius: 8px; border: 2px solid #e0e0e0;">
      </div>

      <div class="movie-grid" *ngIf="movies.length > 0">
        <div class="movie-card" *ngFor="let movie of movies">
          <h3>{{ movie.movieName }}</h3>
          <p><strong>Theatre:</strong> {{ movie.theatreName }}</p>
          <p><strong>Total Tickets:</strong> {{ movie.totalTickets }}</p>
          <p><strong>Booked:</strong> {{ movie.bookedTickets }}</p>
          <p><strong>Available:</strong> {{ movie.totalTickets - movie.bookedTickets }}</p>
          <span class="status-badge" [ngClass]="movie.ticketStatus === 'SOLD OUT' ? 'status-sold-out' : 'status-available'">
            {{ movie.ticketStatus }}
          </span>
          <div class="mt-20">
            <button 
              class="btn btn-primary" 
              [disabled]="movie.ticketStatus === 'SOLD OUT'"
              [routerLink]="['/book', movie.movieName]"
              [queryParams]="{theatre: movie.theatreName, totalTickets: movie.totalTickets, availableTickets: (movie.totalTickets - movie.bookedTickets)}">
              Book Tickets
            </button>
          </div>
        </div>
      </div>

      <div *ngIf="movies.length === 0 && !isLoading" class="text-center">
        <p>No movies found</p>
      </div>

      <div *ngIf="isLoading" class="text-center">
        <p>Loading movies...</p>
      </div>
    </div>
  `
})
export class UserDashboardComponent implements OnInit {
  movies: Movie[] = [];
  searchTerm: string = '';
  isLoading: boolean = false;
  userName: string = '';

  constructor(
    private movieService: MovieService,
    private authService: AuthService
  ) {
    const user = this.authService.getCurrentUser();
    if (!user) {
      // Redirect to landing if not logged in
      window.location.href = '/';
    } else {
      this.userName = user.firstName + ' ' + user.lastName;
    }
  }

  ngOnInit(): void {
    this.loadMovies();
  }

  loadMovies(): void {
    this.isLoading = true;
    this.movieService.getAllMovies().subscribe({
      next: (response) => {
        this.isLoading = false;
        if (response.success && response.data) {
          this.movies = response.data;
        }
      },
      error: (error) => {
        this.isLoading = false;
        console.error('Error loading movies:', error);
      }
    });
  }

  searchMovies(): void {
    if (this.searchTerm.trim() === '') {
      this.loadMovies();
      return;
    }

    this.isLoading = true;
    this.movieService.searchMovies(this.searchTerm).subscribe({
      next: (response) => {
        this.isLoading = false;
        if (response.success && response.data) {
          this.movies = response.data;
        }
      },
      error: (error) => {
        this.isLoading = false;
        console.error('Error searching movies:', error);
      }
    });
  }
}
