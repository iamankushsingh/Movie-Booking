import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, AbstractControl, ValidationErrors } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { RegisterRequest } from '../../models/user.model';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="card">
      <h2 class="text-center mb-20">Register</h2>
      
      <form [formGroup]="registerForm" (ngSubmit)="onSubmit()">
        <div class="form-group">
          <label for="firstName">First Name *</label>
          <input id="firstName" type="text" formControlName="firstName" [class.error]="isFieldInvalid('firstName')">
          <div class="error-message" *ngIf="isFieldInvalid('firstName')">
            {{ getErrorMessage('firstName') }}
          </div>
        </div>

        <div class="form-group">
          <label for="lastName">Last Name *</label>
          <input id="lastName" type="text" formControlName="lastName" [class.error]="isFieldInvalid('lastName')">
          <div class="error-message" *ngIf="isFieldInvalid('lastName')">
            {{ getErrorMessage('lastName') }}
          </div>
        </div>

        <div class="form-group">
          <label for="email">Email *</label>
          <input id="email" type="email" formControlName="email" [class.error]="isFieldInvalid('email')">
          <div class="error-message" *ngIf="isFieldInvalid('email')">
            {{ getErrorMessage('email') }}
          </div>
        </div>

        <div class="form-group">
          <label for="loginId">Login ID *</label>
          <input id="loginId" type="text" formControlName="loginId" [class.error]="isFieldInvalid('loginId')">
          <div class="error-message" *ngIf="isFieldInvalid('loginId')">
            {{ getErrorMessage('loginId') }}
          </div>
        </div>

        <div class="form-group">
          <label for="password">Password *</label>
          <input id="password" type="password" formControlName="password" [class.error]="isFieldInvalid('password')" (input)="onPasswordChange()">
          <div class="error-message" *ngIf="isFieldInvalid('password')">
            {{ getErrorMessage('password') }}
          </div>
        </div>

        <div class="form-group">
          <label for="confirmPassword">Confirm Password *</label>
          <input id="confirmPassword" type="password" formControlName="confirmPassword" [class.error]="isFieldInvalid('confirmPassword') || (passwordDoesNotMatch && registerForm.get('confirmPassword')?.value)" (input)="onPasswordChange()">
          <div class="error-message" *ngIf="isFieldInvalid('confirmPassword')">
            {{ getErrorMessage('confirmPassword') }}
          </div>
          <div class="error-message" *ngIf="passwordDoesNotMatch && registerForm.get('confirmPassword')?.value">
            ⚠️ Passwords do not match
          </div>
          <div class="success-message" *ngIf="passwordsMatch && registerForm.get('password')?.value && registerForm.get('confirmPassword')?.value">
            ✓ Passwords match
          </div>
        </div>

        <div class="form-group">
          <label for="contactNumber">Contact Number *</label>
          <input id="contactNumber" type="text" formControlName="contactNumber" [class.error]="isFieldInvalid('contactNumber')">
          <div class="error-message" *ngIf="isFieldInvalid('contactNumber')">
            {{ getErrorMessage('contactNumber') }}
          </div>
        </div>

        <div class="alert alert-error" *ngIf="errorMessage">
          {{ errorMessage }}
        </div>

        <div class="alert alert-success" *ngIf="successMessage">
          {{ successMessage }}
        </div>

        <button type="submit" class="btn btn-primary" [disabled]="registerForm.invalid || isLoading">
          {{ isLoading ? 'Registering...' : 'Register' }}
        </button>
      </form>
    </div>
  `
})
export class RegisterComponent {
  registerForm: FormGroup;
  errorMessage: string = '';
  successMessage: string = '';
  isLoading: boolean = false;
  passwordsMatch: boolean = false;
  passwordDoesNotMatch: boolean = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.registerForm = this.fb.group({
      firstName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
      lastName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
      email: ['', [Validators.required, Validators.email]],
      loginId: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(20)]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', [Validators.required]],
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

  onPasswordChange(): void {
    const password = this.registerForm.get('password')?.value;
    const confirmPassword = this.registerForm.get('confirmPassword')?.value;
    
    if (password && confirmPassword) {
      this.passwordsMatch = password === confirmPassword;
      this.passwordDoesNotMatch = password !== confirmPassword;
    } else {
      this.passwordsMatch = false;
      this.passwordDoesNotMatch = false;
    }
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.registerForm.get(fieldName);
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
      return `${fieldName} must be at least ${field.errors?.['minlength'].requiredLength} characters`;
    }
    if (field?.hasError('maxlength')) {
      return `${fieldName} must be at most ${field.errors?.['maxlength'].requiredLength} characters`;
    }
    if (field?.hasError('pattern')) {
      return 'Contact number must be exactly 10 digits';
    }
    return '';
  }

  onSubmit(): void {
    if (this.registerForm.valid) {
      this.isLoading = true;
      this.errorMessage = '';
      this.successMessage = '';

      const request: RegisterRequest = this.registerForm.value;
      this.authService.register(request).subscribe({
        next: (response) => {
          this.isLoading = false;
          if (response.success) {
            this.successMessage = 'Registration successful! Redirecting to login...';
            setTimeout(() => {
              this.router.navigate(['/login']);
            }, 2000);
          } else {
            this.errorMessage = response.message;
          }
        },
        error: (error) => {
          this.isLoading = false;
          this.errorMessage = error.error?.message || 'Registration failed. Please try again.';
        }
      });
    }
  }
}
