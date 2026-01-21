import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MovieService } from '../../services/movie.service';
import { Movie } from '../../models/movie.model';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-movie-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  template: `
    <div class="card">
      <h2 class="text-center mb-20">Available Movies</h2>
      
      <div class="form-group">
        <input type="text" [(ngModel)]="searchTerm" placeholder="Search movies..." (input)="searchMovies()">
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
export class MovieListComponent implements OnInit {
  movies: Movie[] = [];
  searchTerm: string = '';
  isLoading: boolean = false;

  constructor(private movieService: MovieService) { }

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
