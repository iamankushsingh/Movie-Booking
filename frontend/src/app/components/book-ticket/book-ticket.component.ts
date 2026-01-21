import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { TicketService } from '../../services/ticket.service';
import { BookTicketRequest } from '../../models/movie.model';
import { MovieService } from '../../services/movie.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-book-ticket',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="card">
      <h2 class="text-center mb-20">Book Tickets for {{ movieName }}</h2>
      
      <div *ngIf="movieInfo" class="mb-20">
        <p><strong>Theatre:</strong> {{ theatreName }}</p>
        <p><strong>Available Tickets:</strong> {{ availableTickets }}</p>
        <p><strong>Status:</strong> 
          <span class="status-badge" [ngClass]="availableTickets === 0 ? 'status-sold-out' : 'status-available'">
            {{ availableTickets === 0 ? 'SOLD OUT' : 'BOOK ASAP' }}
          </span>
        </p>
      </div>

      <form [formGroup]="bookingForm" (ngSubmit)="onSubmit()">
        <div class="form-group">
          <label for="numberOfTickets">Number of Tickets *</label>
          <input 
            id="numberOfTickets" 
            type="number" 
            formControlName="numberOfTickets" 
            [max]="availableTickets"
            min="1"
            [class.error]="isFieldInvalid('numberOfTickets')">
          <div class="error-message" *ngIf="isFieldInvalid('numberOfTickets')">
            {{ getErrorMessage('numberOfTickets') }}
          </div>
        </div>

        <div class="form-group">
          <label>Seat Selection *</label>
          <div class="seat-selection" *ngIf="availableTickets > 0">
            <div 
              *ngFor="let seat of seats" 
              class="seat"
              [ngClass]="getSeatClass(seat)"
              (click)="toggleSeat(seat)">
              {{ seat }}
            </div>
          </div>
          <div class="error-message" *ngIf="bookingForm.get('seatNumbers')?.hasError('required') && bookingForm.get('seatNumbers')?.touched">
            Please select seats
          </div>
          <p class="mt-20"><strong>Selected Seats:</strong> {{ selectedSeats.join(', ') || 'None' }}</p>
        </div>

        <input type="hidden" formControlName="seatNumbers">

        <div class="alert alert-error" *ngIf="errorMessage">
          {{ errorMessage }}
        </div>

        <div class="alert alert-success" *ngIf="successMessage">
          {{ successMessage }}
        </div>

        <button 
          type="submit" 
          class="btn btn-primary" 
          [disabled]="bookingForm.invalid || isLoading || availableTickets === 0">
          {{ isLoading ? 'Booking...' : 'Book Tickets' }}
        </button>
      </form>
    </div>
  `
})
export class BookTicketComponent implements OnInit {
  bookingForm: FormGroup;
  movieName: string = '';
  theatreName: string = '';
  availableTickets: number = 0;
  totalTickets: number = 0;
  movieInfo: any = null;
  seats: string[] = [];
  selectedSeats: string[] = [];
  bookedSeats: Set<string> = new Set();
  errorMessage: string = '';
  successMessage: string = '';
  isLoading: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private fb: FormBuilder,
    private ticketService: TicketService,
    private movieService: MovieService,
    private authService: AuthService
  ) {
    this.bookingForm = this.fb.group({
      numberOfTickets: [1, [Validators.required, Validators.min(1)]],
      seatNumbers: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.movieName = params['movieName'];
    });

    this.route.queryParams.subscribe(params => {
      this.theatreName = params['theatre'] || '';
      this.totalTickets = parseInt(params['totalTickets'] || '100');
      this.availableTickets = parseInt(params['availableTickets'] || '100');
      this.movieInfo = { movieName: this.movieName, theatreName: this.theatreName };
    });

    this.initializeSeats();
    this.loadBookedSeats();
  }

  initializeSeats(): void {
    // Generate seat numbers (e.g., A1, A2, ..., A10, B1, B2, ...)
    const rows = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J'];
    const cols = 10;
    this.seats = [];
    for (let row of rows) {
      for (let col = 1; col <= cols; col++) {
        this.seats.push(`${row}${col}`);
      }
    }
  }

  loadBookedSeats(): void {
    // In a real app, fetch booked seats from the backend
    // For now, we'll rely on the backend validation
  }

  getSeatClass(seat: string): string {
    if (this.selectedSeats.includes(seat)) {
      return 'selected';
    }
    if (this.bookedSeats.has(seat)) {
      return 'occupied';
    }
    return 'available';
  }

  toggleSeat(seat: string): void {
    if (this.bookedSeats.has(seat)) {
      return; // Can't select booked seats
    }

    const index = this.selectedSeats.indexOf(seat);
    if (index > -1) {
      this.selectedSeats.splice(index, 1);
    } else {
      const numberOfTickets = this.bookingForm.get('numberOfTickets')?.value || 0;
      if (this.selectedSeats.length >= numberOfTickets) {
        this.errorMessage = `You can only select ${numberOfTickets} seat(s)`;
        return;
      }
      this.selectedSeats.push(seat);
      this.errorMessage = '';
    }
    
    this.bookingForm.patchValue({
      seatNumbers: this.selectedSeats.join(',')
    });

    // Validate seat count matches ticket count
    this.validateSeatCount();
  }

  validateSeatCount(): void {
    const numberOfTickets = this.bookingForm.get('numberOfTickets')?.value || 0;
    if (this.selectedSeats.length > numberOfTickets) {
      this.selectedSeats = this.selectedSeats.slice(0, numberOfTickets);
      this.bookingForm.patchValue({
        seatNumbers: this.selectedSeats.join(',')
      });
    }
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.bookingForm.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

  getErrorMessage(fieldName: string): string {
    const field = this.bookingForm.get(fieldName);
    if (field?.hasError('required')) {
      return `${fieldName} is required`;
    }
    if (field?.hasError('min')) {
      return 'Number of tickets must be at least 1';
    }
    const numberOfTickets = this.bookingForm.get('numberOfTickets')?.value || 0;
    if (numberOfTickets > this.availableTickets) {
      return `Only ${this.availableTickets} tickets available`;
    }
    return '';
  }

  onSubmit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    const numberOfTickets = this.bookingForm.get('numberOfTickets')?.value;
    const seatNumbers = this.bookingForm.get('seatNumbers')?.value;

    // Validate seat count matches ticket count
    if (this.selectedSeats.length !== numberOfTickets) {
      this.errorMessage = `Please select exactly ${numberOfTickets} seat(s)`;
      return;
    }

    if (numberOfTickets > this.availableTickets) {
      this.errorMessage = `Only ${this.availableTickets} tickets available`;
      return;
    }

    if (this.bookingForm.valid) {
      this.isLoading = true;

      const user = this.authService.getCurrentUser();
      const request: BookTicketRequest = {
        movieName: this.movieName,
        theatreName: this.theatreName,
        numberOfTickets: numberOfTickets,
        seatNumbers: seatNumbers,
        userId: user?.id
      };

      this.ticketService.bookTicket(this.movieName, request).subscribe({
        next: (response) => {
          this.isLoading = false;
          if (response.success) {
            this.successMessage = 'Tickets booked successfully! Redirecting...';
            setTimeout(() => {
              this.router.navigate(['/user-dashboard']);
            }, 2000);
          } else {
            this.errorMessage = response.message;
          }
        },
        error: (error) => {
          this.isLoading = false;
          this.errorMessage = error.error?.message || 'Booking failed. Please try again.';
        }
      });
    }
  }
}
