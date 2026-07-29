import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/api-response.model';
import { BookTicketRequest, Ticket } from '../models/movie.model';
import { API_BASE } from '../config';

@Injectable({
  providedIn: 'root'
})
export class TicketService {
  private apiUrl = API_BASE;

  constructor(private http: HttpClient) { }

  bookTicket(movieName: string, request: BookTicketRequest): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.apiUrl}/${movieName}/add`, request);
  }

  getTicketsByMovie(movieId: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/tickets/movie/${movieId}`);
  }

  getTicketsByUser(userId: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/tickets/user/${userId}`);
  }

  getAllTickets(): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/tickets/all`);
  }
}
