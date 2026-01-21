import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MovieService } from '../../services/movie.service';
import { TicketService } from '../../services/ticket.service';
import { Movie, Ticket } from '../../models/movie.model';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="admin-container">
      <!-- Tab Navigation -->
      <div class="tabs">
        <button 
          class="tab-btn" 
          [class.active]="activeTab === 'movies'"
          (click)="activeTab = 'movies'">
          Movie Management
        </button>
        <button 
          class="tab-btn"
          [class.active]="activeTab === 'tickets'"
          (click)="activeTab = 'tickets'">
          View All Tickets
        </button>
      </div>

      <!-- Movie Management Tab -->
      <div *ngIf="activeTab === 'movies'" class="tab-content">
        <div class="card">
          <h2>Movie Management</h2>
          
          <!-- Add Movie Form -->
          <div class="form-section">
            <h3>Add New Movie</h3>
            <form (ngSubmit)="addMovie()" class="form-group">
              <div class="form-row">
                <div class="form-col">
                  <label for="movieName">Movie Name:</label>
                  <input 
                    type="text" 
                    id="movieName"
                    [(ngModel)]="newMovie.movieName"
                    name="movieName"
                    placeholder="Enter movie name"
                    required>
                </div>
                <div class="form-col">
                  <label for="theatreName">Theatre Name:</label>
                  <input 
                    type="text" 
                    id="theatreName"
                    [(ngModel)]="newMovie.theatreName"
                    name="theatreName"
                    placeholder="Enter theatre name"
                    required>
                </div>
              </div>

              <div class="form-row">
                <div class="form-col">
                  <label for="totalTickets">Total Tickets:</label>
                  <input 
                    type="number" 
                    id="totalTickets"
                    [(ngModel)]="newMovie.totalTickets"
                    name="totalTickets"
                    placeholder="Enter total tickets"
                    min="1"
                    required>
                </div>
                <div class="form-col">
                  <label for="ticketStatus">Initial Status:</label>
                  <select 
                    id="ticketStatus"
                    [(ngModel)]="newMovie.ticketStatus"
                    name="ticketStatus">
                    <option value="BOOK ASAP">BOOK ASAP</option>
                    <option value="SOLD OUT">SOLD OUT</option>
                  </select>
                </div>
              </div>

              <button type="submit" class="btn btn-success" [disabled]="isAddingMovie">
                {{ isAddingMovie ? 'Adding...' : 'Add Movie' }}
              </button>
            </form>
            <div class="alert alert-success" *ngIf="successMessage">{{ successMessage }}</div>
            <div class="alert alert-error" *ngIf="errorMessage">{{ errorMessage }}</div>
          </div>

          <!-- Movies List -->
          <div class="form-section">
            <h3>Manage Existing Movies</h3>
            
            <div class="movies-grid">
              <div *ngFor="let movie of movies" class="movie-card">
                <div class="card-header">
                  <h4>{{ movie.movieName }}</h4>
                  <span class="theatre-name">{{ movie.theatreName }}</span>
                </div>

                <div class="card-body">
                  <p><strong>Total Tickets:</strong> {{ movie.totalTickets }}</p>
                  <p><strong>Booked Tickets:</strong> {{ movie.bookedTickets }}</p>
                  <p><strong>Available:</strong> {{ movie.totalTickets - movie.bookedTickets }}</p>
                  <p>
                    <strong>Status:</strong>
                    <span class="status-badge" [ngClass]="movie.ticketStatus === 'SOLD OUT' ? 'status-sold-out' : 'status-available'">
                      {{ movie.ticketStatus }}
                    </span>
                  </p>
                </div>

                <div class="card-actions">
                  <button class="btn btn-sm btn-primary" (click)="editMovie(movie)">Edit</button>
                  <button class="btn btn-sm btn-warning" (click)="updateMovieStatus(movie)">Toggle Status</button>
                  <button class="btn btn-sm btn-danger" (click)="deleteMovieConfirm(movie)">Delete</button>
                </div>
              </div>
            </div>

            <div *ngIf="movies.length === 0" class="no-movies">
              <p>No movies found. Add a new movie to get started.</p>
            </div>
          </div>
        </div>

        <!-- Edit Movie Modal -->
        <div *ngIf="editingMovie" class="modal-overlay" (click)="editingMovie = null">
          <div class="modal" (click)="$event.stopPropagation()">
            <div class="modal-header">
              <h3>Edit Movie</h3>
              <button class="close-btn" (click)="editingMovie = null">&times;</button>
            </div>

            <div class="modal-body">
              <form (ngSubmit)="updateMovie()">
                <div class="form-group">
                  <label for="editMovieName">Movie Name:</label>
                  <input 
                    type="text" 
                    id="editMovieName"
                    [(ngModel)]="editingMovie.movieName"
                    name="editMovieName"
                    required>
                </div>

                <div class="form-group">
                  <label for="editTheatreName">Theatre Name:</label>
                  <input 
                    type="text" 
                    id="editTheatreName"
                    [(ngModel)]="editingMovie.theatreName"
                    name="editTheatreName"
                    required>
                </div>

                <div class="form-group">
                  <label for="editTotalTickets">Total Tickets:</label>
                  <input 
                    type="number" 
                    id="editTotalTickets"
                    [(ngModel)]="editingMovie.totalTickets"
                    name="editTotalTickets"
                    min="1"
                    required>
                </div>

                <div class="form-group">
                  <label for="editTicketStatus">Ticket Status:</label>
                  <select 
                    id="editTicketStatus"
                    [(ngModel)]="editingMovie.ticketStatus"
                    name="editTicketStatus">
                    <option value="BOOK ASAP">BOOK ASAP</option>
                    <option value="SOLD OUT">SOLD OUT</option>
                  </select>
                </div>

                <div class="modal-actions">
                  <button type="submit" class="btn btn-success" [disabled]="isUpdatingMovie">
                    {{ isUpdatingMovie ? 'Saving...' : 'Save Changes' }}
                  </button>
                  <button type="button" class="btn btn-secondary" (click)="editingMovie = null">Cancel</button>
                </div>
              </form>
            </div>
          </div>
        </div>

        <!-- Delete Confirmation Modal -->
        <div *ngIf="deleteConfirmation" class="modal-overlay" (click)="deleteConfirmation = null">
          <div class="modal confirm-modal" (click)="$event.stopPropagation()">
            <div class="modal-header">
              <h3>Delete Movie</h3>
            </div>
            <div class="modal-body">
              <p class="warning-text">
                <strong>Warning!</strong> This will delete the movie "{{ deleteConfirmation.movieName }}" 
                and <strong>all booked tickets</strong> associated with it. This action cannot be undone.
              </p>
              <p>Are you sure you want to proceed?</p>
            </div>
            <div class="modal-actions">
              <button class="btn btn-danger" (click)="deleteMovie()" [disabled]="isDeletingMovie">
                {{ isDeletingMovie ? 'Deleting...' : 'Yes, Delete' }}
              </button>
              <button class="btn btn-secondary" (click)="deleteConfirmation = null">Cancel</button>
            </div>
          </div>
        </div>
      </div>

      <!-- View All Tickets Tab -->
      <div *ngIf="activeTab === 'tickets'" class="tab-content">
        <div class="card">
          <h2>All Booked Tickets</h2>

          <div class="tickets-header">
            <p><strong>Total Booked Tickets:</strong> {{ allTickets.length }}</p>
            <button class="btn btn-primary" (click)="loadAllTickets()" [disabled]="isLoadingTickets">
              {{ isLoadingTickets ? 'Loading...' : 'Refresh' }}
            </button>
          </div>

          <div *ngIf="allTickets.length > 0" class="tickets-table">
            <table>
              <thead>
                <tr>
                  <th>Ticket ID</th>
                  <th>Movie Name</th>
                  <th>Theatre</th>
                  <th>Number of Tickets</th>
                  <th>Seat Numbers</th>
                  <th>User ID</th>
                </tr>
              </thead>
              <tbody>
                <tr *ngFor="let ticket of allTickets">
                  <td>{{ ticket.id }}</td>
                  <td>{{ ticket.movie.movieName || 'N/A' }}</td>
                  <td>{{ ticket.movie.theatreName || 'N/A' }}</td>
                  <td class="text-center">{{ ticket.numberOfTickets }}</td>
                  <td>{{ ticket.seatNumbers }}</td>
                  <td class="text-center">{{ ticket.userId || 'Guest' }}</td>
                </tr>
              </tbody>
            </table>
          </div>

          <div *ngIf="allTickets.length === 0 && !isLoadingTickets" class="no-tickets">
            <p>No booked tickets found.</p>
          </div>

          <div class="alert alert-error" *ngIf="ticketError">{{ ticketError }}</div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .admin-container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 20px;
    }

    .tabs {
      display: flex;
      gap: 10px;
      margin-bottom: 20px;
      border-bottom: 2px solid #e0e0e0;
    }

    .tab-btn {
      padding: 12px 20px;
      border: none;
      background: none;
      cursor: pointer;
      font-size: 16px;
      font-weight: 600;
      color: #333;
      border-bottom: 3px solid transparent;
      transition: all 0.3s ease;
    }

    .tab-btn:hover {
      color: #0056b3;
    }

    .tab-btn.active {
      color: #007bff;
      border-bottom-color: #007bff;
    }

    .tab-content {
      animation: fadeIn 0.3s ease;
    }

    @keyframes fadeIn {
      from {
        opacity: 0;
      }
      to {
        opacity: 1;
      }
    }

    .card {
      background: white;
      border: 1px solid #e0e0e0;
      border-radius: 8px;
      padding: 25px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    .card h2 {
      color: #333;
      margin-top: 0;
      margin-bottom: 25px;
      font-size: 24px;
      border-bottom: 2px solid #f0f0f0;
      padding-bottom: 15px;
    }

    .card h3 {
      color: #555;
      font-size: 18px;
      margin-top: 0;
      margin-bottom: 15px;
    }

    .form-section {
      margin-bottom: 30px;
      padding-bottom: 20px;
      border-bottom: 1px solid #f0f0f0;
    }

    .form-section:last-child {
      border-bottom: none;
      margin-bottom: 0;
      padding-bottom: 0;
    }

    .form-group {
      margin-bottom: 20px;
    }

    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 20px;
      margin-bottom: 20px;
    }

    .form-col {
      display: flex;
      flex-direction: column;
    }

    label {
      margin-bottom: 8px;
      font-weight: 600;
      color: #333;
      font-size: 14px;
    }

    input[type="text"],
    input[type="number"],
    select {
      padding: 12px;
      border: 1px solid #ddd;
      border-radius: 4px;
      font-size: 14px;
      transition: border-color 0.3s;
    }

    input[type="text"]:focus,
    input[type="number"]:focus,
    select:focus {
      outline: none;
      border-color: #007bff;
      box-shadow: 0 0 0 3px rgba(0, 123, 255, 0.1);
    }

    .btn {
      padding: 10px 20px;
      border: none;
      border-radius: 4px;
      font-size: 14px;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
      display: inline-block;
    }

    .btn:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }

    .btn-success {
      background: #28a745;
      color: white;
    }

    .btn-success:hover:not(:disabled) {
      background: #218838;
    }

    .btn-primary {
      background: #007bff;
      color: white;
    }

    .btn-primary:hover:not(:disabled) {
      background: #0056b3;
    }

    .btn-warning {
      background: #ffc107;
      color: #333;
    }

    .btn-warning:hover:not(:disabled) {
      background: #e0a800;
    }

    .btn-danger {
      background: #dc3545;
      color: white;
    }

    .btn-danger:hover:not(:disabled) {
      background: #c82333;
    }

    .btn-secondary {
      background: #6c757d;
      color: white;
    }

    .btn-secondary:hover:not(:disabled) {
      background: #5a6268;
    }

    .btn-sm {
      padding: 6px 12px;
      font-size: 12px;
    }

    .movies-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 20px;
      margin-top: 20px;
    }

    .movie-card {
      border: 1px solid #e0e0e0;
      border-radius: 8px;
      overflow: hidden;
      background: white;
      transition: all 0.3s ease;
      display: flex;
      flex-direction: column;
    }

    .movie-card:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      transform: translateY(-2px);
    }

    .card-header {
      background: #f8f9fa;
      padding: 15px;
      border-bottom: 1px solid #e0e0e0;
    }

    .card-header h4 {
      margin: 0 0 5px 0;
      color: #333;
      font-size: 16px;
    }

    .theatre-name {
      color: #666;
      font-size: 13px;
      font-style: italic;
    }

    .card-body {
      padding: 15px;
      flex-grow: 1;
    }

    .card-body p {
      margin: 10px 0;
      font-size: 14px;
      color: #555;
    }

    .card-body strong {
      color: #333;
    }

    .status-badge {
      display: inline-block;
      padding: 4px 12px;
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;
    }

    .status-available {
      background: #d4edda;
      color: #155724;
    }

    .status-sold-out {
      background: #f8d7da;
      color: #721c24;
    }

    .card-actions {
      display: flex;
      gap: 10px;
      padding: 15px;
      border-top: 1px solid #e0e0e0;
      background: #f8f9fa;
    }

    .card-actions button {
      flex: 1;
    }

    .no-movies,
    .no-tickets {
      text-align: center;
      padding: 40px 20px;
      color: #999;
      font-size: 16px;
    }

    .alert {
      padding: 15px;
      border-radius: 4px;
      margin: 20px 0;
      font-size: 14px;
    }

    .alert-success {
      background: #d4edda;
      color: #155724;
      border: 1px solid #c3e6cb;
    }

    .alert-error {
      background: #f8d7da;
      color: #721c24;
      border: 1px solid #f5c6cb;
    }

    .modal-overlay {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0, 0, 0, 0.5);
      display: flex;
      justify-content: center;
      align-items: center;
      z-index: 1000;
    }

    .modal {
      background: white;
      border-radius: 8px;
      width: 90%;
      max-width: 500px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
      animation: slideIn 0.3s ease;
    }

    @keyframes slideIn {
      from {
        transform: translateY(-50px);
        opacity: 0;
      }
      to {
        transform: translateY(0);
        opacity: 1;
      }
    }

    .modal-header {
      padding: 20px;
      border-bottom: 1px solid #e0e0e0;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .modal-header h3 {
      margin: 0;
      font-size: 20px;
      color: #333;
    }

    .close-btn {
      background: none;
      border: none;
      font-size: 28px;
      cursor: pointer;
      color: #999;
      padding: 0;
      width: 30px;
      height: 30px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .close-btn:hover {
      color: #333;
    }

    .modal-body {
      padding: 20px;
    }

    .modal-actions {
      display: flex;
      gap: 10px;
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #e0e0e0;
    }

    .modal-actions button {
      flex: 1;
    }

    .confirm-modal {
      max-width: 400px;
    }

    .warning-text {
      color: #721c24;
      background: #f8d7da;
      padding: 15px;
      border-radius: 4px;
      border: 1px solid #f5c6cb;
      margin-bottom: 15px;
    }

    .tickets-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      padding: 15px;
      background: #f8f9fa;
      border-radius: 4px;
    }

    .tickets-header p {
      margin: 0;
      font-size: 16px;
      color: #333;
    }

    .tickets-table {
      overflow-x: auto;
    }

    table {
      width: 100%;
      border-collapse: collapse;
      margin-top: 20px;
    }

    thead {
      background: #f8f9fa;
    }

    th {
      padding: 15px;
      text-align: left;
      font-weight: 600;
      color: #333;
      border-bottom: 2px solid #ddd;
      font-size: 14px;
    }

    td {
      padding: 12px 15px;
      border-bottom: 1px solid #e0e0e0;
      font-size: 14px;
      color: #555;
    }

    tbody tr:hover {
      background: #f8f9fa;
    }

    .text-center {
      text-align: center;
    }

    @media (max-width: 768px) {
      .form-row {
        grid-template-columns: 1fr;
      }

      .movies-grid {
        grid-template-columns: 1fr;
      }

      .tabs {
        flex-wrap: wrap;
      }

      .tab-btn {
        padding: 10px 15px;
        font-size: 14px;
      }

      .modal {
        width: 95%;
      }

      .tickets-header {
        flex-direction: column;
        gap: 15px;
        align-items: flex-start;
      }

      table {
        font-size: 12px;
      }

      th, td {
        padding: 10px;
      }
    }
  `]
})
export class AdminComponent implements OnInit {
  activeTab: 'movies' | 'tickets' = 'movies';

  // Movies Management
  movies: Movie[] = [];
  newMovie: Movie = this.initializeNewMovie();
  editingMovie: Movie | null = null;
  deleteConfirmation: Movie | null = null;

  // Tickets Management
  allTickets: any[] = [];

  // Loading States
  isLoadingMovies = false;
  isAddingMovie = false;
  isUpdatingMovie = false;
  isDeletingMovie = false;
  isLoadingTickets = false;

  // Messages
  errorMessage = '';
  successMessage = '';
  ticketError = '';

  constructor(
    private movieService: MovieService,
    private ticketService: TicketService
  ) { }

  ngOnInit(): void {
    this.loadMovies();
  }

  private initializeNewMovie(): Movie {
    return {
      id: 0,
      movieName: '',
      theatreName: '',
      totalTickets: 100,
      ticketStatus: 'BOOK ASAP',
      bookedTickets: 0
    };
  }

  loadMovies(): void {
    this.isLoadingMovies = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.movieService.getAllMovies().subscribe({
      next: (response) => {
        this.isLoadingMovies = false;
        if (response.success && response.data) {
          this.movies = response.data;
        }
      },
      error: (error) => {
        this.isLoadingMovies = false;
        this.errorMessage = 'Failed to load movies';
        console.error('Error loading movies:', error);
      }
    });
  }

  addMovie(): void {
    if (!this.newMovie.movieName || !this.newMovie.theatreName || !this.newMovie.totalTickets) {
      this.errorMessage = 'Please fill all required fields';
      return;
    }

    this.isAddingMovie = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.movieService.addMovie(this.newMovie).subscribe({
      next: (response) => {
        this.isAddingMovie = false;
        if (response.success) {
          this.successMessage = 'Movie added successfully!';
          this.newMovie = this.initializeNewMovie();
          this.loadMovies();
          setTimeout(() => this.successMessage = '', 3000);
        }
      },
      error: (error) => {
        this.isAddingMovie = false;
        this.errorMessage = error.error?.message || 'Failed to add movie';
      }
    });
  }

  editMovie(movie: Movie): void {
    this.editingMovie = { ...movie };
    this.errorMessage = '';
    this.successMessage = '';
  }

  updateMovie(): void {
    if (!this.editingMovie || !this.editingMovie.id) {
      return;
    }

    this.isUpdatingMovie = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.movieService.updateMovie(this.editingMovie.id, this.editingMovie).subscribe({
      next: (response) => {
        this.isUpdatingMovie = false;
        if (response.success) {
          this.successMessage = 'Movie updated successfully!';
          this.editingMovie = null;
          this.loadMovies();
          setTimeout(() => this.successMessage = '', 3000);
        }
      },
      error: (error) => {
        this.isUpdatingMovie = false;
        this.errorMessage = error.error?.message || 'Failed to update movie';
      }
    });
  }

  updateMovieStatus(movie: Movie): void {
    const updatedMovie = { ...movie };
    updatedMovie.ticketStatus = updatedMovie.ticketStatus === 'BOOK ASAP' ? 'SOLD OUT' : 'BOOK ASAP';

    this.movieService.updateMovie(movie.id, updatedMovie).subscribe({
      next: (response) => {
        if (response.success) {
          this.successMessage = `Movie status updated to ${updatedMovie.ticketStatus}!`;
          this.loadMovies();
          setTimeout(() => this.successMessage = '', 3000);
        }
      },
      error: (error) => {
        this.errorMessage = 'Failed to update movie status';
        console.error('Error:', error);
      }
    });
  }

  deleteMovieConfirm(movie: Movie): void {
    this.deleteConfirmation = movie;
    this.errorMessage = '';
    this.successMessage = '';
  }

  deleteMovie(): void {
    if (!this.deleteConfirmation) {
      return;
    }

    this.isDeletingMovie = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.movieService.deleteMovie(this.deleteConfirmation.movieName, this.deleteConfirmation.id).subscribe({
      next: (response) => {
        this.isDeletingMovie = false;
        if (response.success) {
          this.successMessage = 'Movie and all associated tickets deleted successfully!';
          this.deleteConfirmation = null;
          this.loadMovies();
          setTimeout(() => this.successMessage = '', 3000);
        }
      },
      error: (error) => {
        this.isDeletingMovie = false;
        this.errorMessage = error.error?.message || 'Failed to delete movie';
      }
    });
  }

  loadAllTickets(): void {
    this.isLoadingTickets = true;
    this.ticketError = '';

    this.ticketService.getAllTickets().subscribe({
      next: (response) => {
        this.isLoadingTickets = false;
        if (response.success && response.data) {
          this.allTickets = response.data;
        }
      },
      error: (error) => {
        this.isLoadingTickets = false;
        this.ticketError = 'Failed to load tickets';
        console.error('Error loading tickets:', error);
      }
    });
  }
}
