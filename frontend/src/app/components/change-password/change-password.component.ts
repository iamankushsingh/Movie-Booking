import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, AbstractControl, ValidationErrors } from '@angular/forms';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="card">
      <div class="card-header">
        <h2>Change Password</h2>
      </div>

      <form [formGroup]="passwordForm" (ngSubmit)="onSubmit()" style="max-width: 600px; margin: 0 auto;">
        <div class="form-group">
          <label for="currentPassword">Current Password *</label>
          <input id="currentPassword" type="password" formControlName="currentPassword" 
                 [class.error]="isFieldInvalid('currentPassword')">
          <span class="error-message" *ngIf="isFieldInvalid('currentPassword')">
            Current password is required
          </span>
        </div>

        <div class="form-group">
          <label for="newPassword">New Password *</label>
          <input id="newPassword" type="password" formControlName="newPassword" 
                 [class.error]="isFieldInvalid('newPassword')">
          <span class="error-message" *ngIf="isFieldInvalid('newPassword')">
            {{ getErrorMessage('newPassword') }}
          </span>
          <span class="error-message" *ngIf="passwordForm.hasError('passwordSame') && passwordForm.get('newPassword')?.touched">
            New password must be different from current password
          </span>
        </div>

        <div class="form-group">
          <label for="confirmPassword">Confirm New Password *</label>
          <input id="confirmPassword" type="password" formControlName="confirmPassword" 
                 [class.error]="isFieldInvalid('confirmPassword')">
          <span class="error-message" *ngIf="isFieldInvalid('confirmPassword')">
            Passwords must match
          </span>
          <span class="error-message" *ngIf="passwordForm.hasError('passwordMismatch') && passwordForm.get('confirmPassword')?.touched">
            Passwords must match
          </span>
        </div>

        <div class="alert alert-error" *ngIf="errorMessage">
          {{ errorMessage }}
        </div>

        <div class="alert alert-success" *ngIf="successMessage">
          {{ successMessage }}
        </div>

        <button type="submit" class="btn btn-primary" [disabled]="passwordForm.invalid || isSubmitting">
          {{ isSubmitting ? 'Changing Password...' : 'Change Password' }}
        </button>
      </form>
    </div>
  `
})
export class ChangePasswordComponent {
  passwordForm: FormGroup;
  errorMessage: string = '';
  successMessage: string = '';
  isSubmitting: boolean = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService
  ) {
    this.passwordForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    }, { validators: [this.passwordMatchValidator.bind(this), this.passwordNotSameValidator.bind(this)] });
  }

  passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
    const newPassword = control.get('newPassword');
    const confirmPassword = control.get('confirmPassword');
    if (newPassword && confirmPassword && newPassword.value !== confirmPassword.value) {
      return { passwordMismatch: true };
    }
    return null;
  }

  passwordNotSameValidator(control: AbstractControl): ValidationErrors | null {
    const currentPassword = control.get('currentPassword');
    const newPassword = control.get('newPassword');
    if (currentPassword && newPassword && currentPassword.value && newPassword.value && currentPassword.value === newPassword.value) {
      return { passwordSame: true };
    }
    return null;
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.passwordForm.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

  getErrorMessage(fieldName: string): string {
    const field = this.passwordForm.get(fieldName);
    if (field?.hasError('required')) {
      return `${fieldName} is required`;
    }
    if (field?.hasError('minlength')) {
      return 'Password must be at least 6 characters';
    }
    return '';
  }

  onSubmit(): void {
    if (this.passwordForm.valid) {
      this.isSubmitting = true;
      this.errorMessage = '';
      this.successMessage = '';

      const user = this.authService.getCurrentUser();
      if (!user) {
        this.errorMessage = 'Please login first';
        this.isSubmitting = false;
        return;
      }

      const { currentPassword, newPassword, confirmPassword } = this.passwordForm.value;
      this.authService.changePassword(user.id, currentPassword, newPassword, confirmPassword).subscribe({
        next: (response) => {
          this.isSubmitting = false;
          if (response.success) {
            this.successMessage = 'Password changed successfully!';
            this.passwordForm.reset();
          } else {
            this.errorMessage = response.message;
          }
        },
        error: (error) => {
          this.isSubmitting = false;
          this.errorMessage = error.error?.message || 'Failed to change password. Please try again.';
        }
      });
    }
  }
}
