import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { ApiResponse } from '../models/api-response.model';
import { User, RegisterRequest, LoginRequest } from '../models/user.model';
import { API_BASE } from '../config';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = API_BASE;
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {
    const storedUser = localStorage.getItem('currentUser');
    if (storedUser) {
      this.currentUserSubject.next(JSON.parse(storedUser));
    }
  }

  register(request: RegisterRequest): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.apiUrl}/register`, request);
  }

  login(request: LoginRequest): Observable<ApiResponse> {
    const params = new HttpParams()
      .set('loginId', request.loginId)
      .set('password', request.password);
    return this.http.get<ApiResponse>(`${this.apiUrl}/login`, { params });
  }

  forgotPassword(username: string): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/${username}/forgot`);
  }

  setCurrentUser(user: User): void {
    localStorage.setItem('currentUser', JSON.stringify(user));
    this.currentUserSubject.next(user);
  }

  logout(): void {
    localStorage.removeItem('currentUser');
    this.currentUserSubject.next(null);
  }

  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  changePassword(userId: number, currentPassword: string, newPassword: string, confirmPassword: string): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${this.apiUrl}/${userId}/change-password`, {
      currentPassword,
      newPassword,
      confirmPassword
    });
  }

  getUser(userId: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/user/${userId}`);
  }
}
