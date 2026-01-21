import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="card">
      <h2 class="text-center mb-20">Login</h2>
      
      <form [formGroup]="loginForm" (ngSubmit)="onSubmit()">
        <div class="form-group">
          <label for="loginId">Login ID *</label>
          <input id="loginId" type="text" formControlName="loginId" [class.error]="isFieldInvalid('loginId')">
          <div class="error-message" *ngIf="isFieldInvalid('loginId')">
            Login ID is required
          </div>
        </div>

        <div class="form-group">
          <label for="password">Password *</label>
          <input id="password" type="password" formControlName="password" [class.error]="isFieldInvalid('password')">
          <div class="error-message" *ngIf="isFieldInvalid('password')">
            Password is required
          </div>
        </div>

        <div class="alert alert-error" *ngIf="errorMessage">
          {{ errorMessage }}
        </div>

        <button type="submit" class="btn btn-primary" [disabled]="loginForm.invalid || isLoading">
          {{ isLoading ? 'Logging in...' : 'Login' }}
        </button>
      </form>

      <div class="mt-20">
        <a (click)="forgotPassword()" style="cursor: pointer; color: #667eea;">Forgot Password?</a>
      </div>
    </div>
  `
})
export class LoginComponent {
  loginForm: FormGroup;
  errorMessage: string = '';
  isLoading: boolean = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.loginForm = this.fb.group({
      loginId: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.loginForm.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

  onSubmit(): void {
    if (this.loginForm.valid) {
      this.isLoading = true;
      this.errorMessage = '';

      const request = this.loginForm.value;
      this.authService.login(request).subscribe({
        next: (response) => {
          this.isLoading = false;
          if (response.success && response.data) {
            this.authService.setCurrentUser(response.data);
            this.router.navigate(['/movies']);
          } else {
            this.errorMessage = response.message || 'Login failed';
          }
        },
        error: (error) => {
          this.isLoading = false;
          this.errorMessage = error.error?.message || 'Invalid credentials. Please try again.';
        }
      });
    }
  }

  forgotPassword(): void {
    const loginId = this.loginForm.get('loginId')?.value;
    if (!loginId) {
      this.errorMessage = 'Please enter your Login ID first';
      return;
    }

    this.authService.forgotPassword(loginId).subscribe({
      next: (response) => {
        alert(response.message || 'Password reset information sent');
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to process password reset';
      }
    });
  }
}
