import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/api-response.model';
import { Movie } from '../models/movie.model';

@Injectable({
  providedIn: 'root'
})
export class MovieService {
  private apiUrl = 'http://localhost:8082/api/v1.0/moviebooking';

  constructor(private http: HttpClient) { }

  getAllMovies(): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/all`);
  }

  searchMovies(movieName: string): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/movies/search/${movieName}`);
  }

  updateTicketStatus(movieName: string, ticket: string): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${this.apiUrl}/${movieName}/update/${ticket}`, {});
  }

  deleteMovie(movieName: string, id: number): Observable<ApiResponse> {
    return this.http.delete<ApiResponse>(`${this.apiUrl}/${movieName}/delete/${id}`);
  }

  addMovie(movie: Movie): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.apiUrl}/add`, movie);
  }

  updateMovie(id: number, movie: Movie): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${this.apiUrl}/${id}/update`, movie);
  }

  getMovieById(id: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/${id}`);
  }
}
