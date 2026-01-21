import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="card">
      <div class="card-header">
        <h2>User Profile</h2>
      </div>

      <div *ngIf="user" style="max-width: 600px; margin: 0 auto;">
        <form [formGroup]="profileForm" (ngSubmit)="onSubmit()" *ngIf="isEditing; else viewMode">
          <div class="form-group">
            <label>First Name</label>
            <input type="text" formControlName="firstName">
          </div>

          <div class="form-group">
            <label>Last Name</label>
            <input type="text" formControlName="lastName">
          </div>

          <div class="form-group">
            <label>Email</label>
            <input type="email" formControlName="email">
          </div>

          <div class="form-group">
            <label>Login ID</label>
            <input type="text" [value]="user.loginId" readonly style="background: #f5f5f5;">
            <small style="color: #666;">Username cannot be changed</small>
          </div>

          <div class="form-group">
            <label>Contact Number</label>
            <input type="text" formControlName="contactNumber">
          </div>

          <div class="form-group">
            <label>Role</label>
            <input type="text" [value]="user.role || 'USER'" readonly style="background: #f5f5f5;">
          </div>

          <div class="alert alert-error" *ngIf="errorMessage">
            {{ errorMessage }}
          </div>

          <div class="alert alert-success" *ngIf="successMessage">
            {{ successMessage }}
          </div>

          <div class="button-group">
            <button type="submit" class="btn btn-primary" [disabled]="profileForm.invalid || isSubmitting">
              {{ isSubmitting ? 'Saving...' : 'Save Changes' }}
            </button>
            <button type="button" class="btn btn-secondary" (click)="cancelEdit()" [disabled]="isSubmitting">
              Cancel
            </button>
          </div>
        </form>

        <ng-template #viewMode>
          <div class="form-group">
            <label>First Name</label>
            <input type="text" [value]="user.firstName" readonly style="background: #f5f5f5;">
          </div>

          <div class="form-group">
            <label>Last Name</label>
            <input type="text" [value]="user.lastName" readonly style="background: #f5f5f5;">
          </div>

          <div class="form-group">
            <label>Email</label>
            <input type="email" [value]="user.email" readonly style="background: #f5f5f5;">
          </div>

          <div class="form-group">
            <label>Login ID</label>
            <input type="text" [value]="user.loginId" readonly style="background: #f5f5f5;">
            <small style="color: #666;">Username cannot be changed</small>
          </div>

          <div class="form-group">
            <label>Contact Number</label>
            <input type="text" [value]="user.contactNumber" readonly style="background: #f5f5f5;">
          </div>

          <div class="form-group">
            <label>Role</label>
            <input type="text" [value]="user.role || 'USER'" readonly style="background: #f5f5f5;">
          </div>

          <div class="alert alert-info">
            <strong>Note:</strong> To change your password, please use the "Change Password" option in the navigation menu.
          </div>

          <button type="button" class="btn btn-primary" (click)="editProfile()">
            Update Profile
          </button>
        </ng-template>
      </div>
    </div>
  `,
  styles: [`
    .button-group {
      display: flex;
      gap: 10px;
      margin-top: 20px;
    }
    .btn-secondary {
      background-color: #6c757d;
    }
    .btn-secondary:hover {
      background-color: #5a6268;
    }
  `]
})
export class ProfileComponent implements OnInit {
  user: User | null = null;
  profileForm: FormGroup;
  isEditing: boolean = false;
  isSubmitting: boolean = false;
  errorMessage: string = '';
  successMessage: string = '';

  constructor(
    private authService: AuthService,
    private fb: FormBuilder
  ) {
    this.profileForm = this.fb.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      contactNumber: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.user = this.authService.getCurrentUser();
    if (!this.user) {
      window.location.href = '/';
    } else {
      this.populateForm();
    }
  }

  populateForm(): void {
    if (this.user) {
      this.profileForm.patchValue({
        firstName: this.user.firstName,
        lastName: this.user.lastName,
        email: this.user.email,
        contactNumber: this.user.contactNumber
      });
    }
  }

  editProfile(): void {
    this.isEditing = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  cancelEdit(): void {
    this.isEditing = false;
    this.populateForm();
    this.errorMessage = '';
    this.successMessage = '';
  }

  onSubmit(): void {
    if (this.profileForm.valid && this.user) {
      this.isSubmitting = true;
      this.errorMessage = '';
      this.successMessage = '';

      const updatedUser: User = {
        ...this.user,
        firstName: this.profileForm.get('firstName')?.value,
        lastName: this.profileForm.get('lastName')?.value,
        email: this.profileForm.get('email')?.value,
        contactNumber: this.profileForm.get('contactNumber')?.value
      };

      // Update user in local storage and service
      this.authService.setCurrentUser(updatedUser);
      this.user = updatedUser;
      this.isEditing = false;
      this.isSubmitting = false;
      this.successMessage = 'Profile updated successfully!';
      
      setTimeout(() => {
        this.successMessage = '';
      }, 3000);
    }
  }
}
