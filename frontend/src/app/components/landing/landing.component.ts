import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, AbstractControl, ValidationErrors } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { RegisterRequest } from '../../models/user.model';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="landing-page">
      <div class="auth-container">
        <!-- Login Card -->
        <div class="auth-card">
          <div class="toggle-tabs">
            <button class="tab" [class.active]="activeTab === 'login'" (click)="activeTab = 'login'">
              Login
            </button>
            <button class="tab" [class.active]="activeTab === 'register'" (click)="activeTab = 'register'">
              Register
            </button>
          </div>

          <div *ngIf="activeTab === 'login'">
            <h2 style="text-align: center; margin-bottom: 30px; color: #667eea;">Welcome Back</h2>
            
            <form [formGroup]="loginForm" (ngSubmit)="onLogin()">
              <div class="form-group">
                <label for="loginId">Login ID *</label>
                <input id="loginId" type="text" formControlName="loginId" [class.error]="isFieldInvalid('loginId')">
                <span class="error-message" *ngIf="isFieldInvalid('loginId')">Login ID is required</span>
              </div>

              <div class="form-group">
                <label for="password">Password *</label>
                <input id="password" type="password" formControlName="password" [class.error]="isFieldInvalid('password')">
                <span class="error-message" *ngIf="isFieldInvalid('password')">Password is required</span>
              </div>

              <div class="alert alert-error" *ngIf="loginError">
                {{ loginError }}
              </div>

              <button type="submit" class="btn btn-primary" style="width: 100%;" [disabled]="loginForm.invalid || isLoggingIn">
                {{ isLoggingIn ? 'Logging in...' : 'Login' }}
              </button>

              <div style="text-align: center; margin-top: 15px;">
                <a (click)="forgotPassword()" style="cursor: pointer; color: #667eea; text-decoration: none;">
                  Forgot Password?
                </a>
              </div>
            </form>
          </div>

          <div *ngIf="activeTab === 'register'">
            <h2 style="text-align: center; margin-bottom: 30px; color: #667eea;">Create Account</h2>
            
            <form [formGroup]="registerForm" (ngSubmit)="onRegister()">
              <div class="form-row">
                <div class="form-group">
                  <label for="firstName">First Name *</label>
                  <input id="firstName" type="text" formControlName="firstName" [class.error]="isFieldInvalid('firstName')">
                  <span class="error-message" *ngIf="isFieldInvalid('firstName')">{{ getErrorMessage('firstName') }}</span>
                </div>

                <div class="form-group">
                  <label for="lastName">Last Name *</label>
                  <input id="lastName" type="text" formControlName="lastName" [class.error]="isFieldInvalid('lastName')">
                  <span class="error-message" *ngIf="isFieldInvalid('lastName')">{{ getErrorMessage('lastName') }}</span>
                </div>
              </div>

              <div class="form-group">
                <label for="email">Email *</label>
                <input id="email" type="email" formControlName="email" [class.error]="isFieldInvalid('email')">
                <span class="error-message" *ngIf="isFieldInvalid('email')">{{ getErrorMessage('email') }}</span>
              </div>

              <div class="form-group">
                <label for="loginId">Login ID *</label>
                <input id="loginId" type="text" formControlName="loginId" [class.error]="isFieldInvalid('loginId')">
                <span class="error-message" *ngIf="isFieldInvalid('loginId')">{{ getErrorMessage('loginId') }}</span>
              </div>

              <div class="form-row">
                <div class="form-group">
                  <label for="password">Password *</label>
                  <input id="password" type="password" formControlName="password" [class.error]="isFieldInvalid('password')">
                  <span class="error-message" *ngIf="isFieldInvalid('password')">{{ getErrorMessage('password') }}</span>
                </div>

                <div class="form-group">
                  <label for="confirmPassword">Confirm Password *</label>
                  <input id="confirmPassword" type="password" formControlName="confirmPassword" [class.error]="isFieldInvalid('confirmPassword')">
                  <span class="error-message" *ngIf="isFieldInvalid('confirmPassword')">Passwords must match</span>
                </div>
              </div>

              <div class="form-group">
                <label for="contactNumber">Contact Number *</label>
                <input id="contactNumber" type="text" formControlName="contactNumber" [class.error]="isFieldInvalid('contactNumber')">
                <span class="error-message" *ngIf="isFieldInvalid('contactNumber')">{{ getErrorMessage('contactNumber') }}</span>
              </div>

              <div class="alert alert-error" *ngIf="registerError">
                {{ registerError }}
              </div>

              <div class="alert alert-success" *ngIf="registerSuccess">
                {{ registerSuccess }}
              </div>

              <button type="submit" class="btn btn-primary" style="width: 100%;" [disabled]="registerForm.invalid || isRegistering">
                {{ isRegistering ? 'Registering...' : 'Register' }}
              </button>
            </form>
          </div>
        </div>

        <!-- Welcome Message -->
        <div style="display: flex; align-items: center; justify-content: center;">
          <div style="color: white; text-align: center;">
            <h1 style="font-size: 48px; margin-bottom: 20px;">Movie Booking System</h1>
            <p style="font-size: 20px; opacity: 0.9;">Book your favorite movies with ease</p>
          </div>
        </div>
      </div>
    </div>
  `
})
export class LandingComponent {
  activeTab: 'login' | 'register' = 'login';
  loginForm: FormGroup;
  registerForm: FormGroup;
  loginError: string = '';
  registerError: string = '';
  registerSuccess: string = '';
  isLoggingIn: boolean = false;
  isRegistering: boolean = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    // Check if user is already logged in
    const user = this.authService.getCurrentUser();
    if (user) {
      const role = user.role || 'USER';
      this.router.navigate([role === 'ADMIN' ? '/admin-dashboard' : '/user-dashboard']);
    }

    this.loginForm = this.fb.group({
      loginId: ['', Validators.required],
      password: ['', Validators.required]
    });

    this.registerForm = this.fb.group({
      firstName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
      lastName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
      email: ['', [Validators.required, Validators.email]],
      loginId: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(20)]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required],
      contactNumber: ['', [Validators.required, Validators.pattern('^[0-9]{10}$')]]
    }, { validators: this.passwordMatchValidator });
  }

  passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
    const password = control.get('password');
    const confirmPassword = control.get('confirmPassword');
    if (password && confirmPassword && password.value !== confirmPassword.value) {
      return { passwordMismatch: true };
    }
    return null;
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.activeTab === 'login' 
      ? this.loginForm.get(fieldName)
      : this.registerForm.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

  getErrorMessage(fieldName: string): string {
    const field = this.registerForm.get(fieldName);
    if (field?.hasError('required')) {
      return `${fieldName} is required`;
    }
    if (field?.hasError('email')) {
      return 'Invalid email format';
    }
    if (field?.hasError('minlength')) {
      return `Must be at least ${field.errors?.['minlength'].requiredLength} characters`;
    }
    if (field?.hasError('maxlength')) {
      return `Must be at most ${field.errors?.['maxlength'].requiredLength} characters`;
    }
    if (field?.hasError('pattern')) {
      return 'Must be exactly 10 digits';
    }
    return '';
  }

  onLogin(): void {
    if (this.loginForm.valid) {
      this.isLoggingIn = true;
      this.loginError = '';
      const request = this.loginForm.value;
      
      this.authService.login(request).subscribe({
        next: (response) => {
          this.isLoggingIn = false;
          if (response.success && response.data) {
            this.authService.setCurrentUser(response.data);
            const role = response.data.role || 'USER';
            this.router.navigate([role === 'ADMIN' ? '/admin-dashboard' : '/user-dashboard']);
          } else {
            this.loginError = response.message || 'Login failed';
          }
        },
        error: (error) => {
          this.isLoggingIn = false;
          this.loginError = error.error?.message || 'Invalid credentials. Please try again.';
        }
      });
    }
  }

  onRegister(): void {
    if (this.registerForm.valid) {
      this.isRegistering = true;
      this.registerError = '';
      this.registerSuccess = '';

      const request: RegisterRequest = this.registerForm.value;
      this.authService.register(request).subscribe({
        next: (response) => {
          this.isRegistering = false;
          if (response.success) {
            this.registerSuccess = 'Registration successful! Please login.';
            setTimeout(() => {
              this.activeTab = 'login';
              this.registerForm.reset();
            }, 2000);
          } else {
            this.registerError = response.message;
          }
        },
        error: (error) => {
          this.isRegistering = false;
          this.registerError = error.error?.message || 'Registration failed. Please try again.';
        }
      });
    }
  }

  forgotPassword(): void {
    const loginId = this.loginForm.get('loginId')?.value;
    if (!loginId) {
      this.loginError = 'Please enter your Login ID first';
      return;
    }

    this.authService.forgotPassword(loginId).subscribe({
      next: (response) => {
        alert(response.message || 'Password reset information sent');
      },
      error: (error) => {
        this.loginError = error.error?.message || 'Failed to process password reset';
      }
    });
  }
}
