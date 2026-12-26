import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { SessionService } from '@core/services/session.service';
import { AdminAuthService } from '../services/admin-auth.service';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-administrator-login',
  imports: [ReactiveFormsModule, CommonModule, RouterModule],
  templateUrl: './administrator-login.html',
  styleUrl: './administrator-login.scss',
})
export class AdministratorLogin {
  formBuilder = inject(FormBuilder);
  adminAuthService = inject(AdminAuthService);
  private session = inject(SessionService);
  router = inject(Router);

  loginForm: FormGroup;
  isLoading = false;
  errorMessage: string | null = null;
  showPassword = false;

  constructor() {
    this.loginForm = this.formBuilder.group({
      email: ['', {
        validators: [Validators.required, Validators.email],
        updateOn: 'change'
      }],
      password: ['', {
        validators: [Validators.required],
        updateOn: 'change'
      }],
    });
  }

  get emailControl() {
    return this.loginForm.get('email');
  }

  get passwordControl() {
    return this.loginForm.get('password');
  }

  isFormValid(): boolean {
    return this.loginForm.valid && this.emailControl?.value && this.passwordControl?.value;
  }

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  login(): void {
    if (!this.isFormValid()) {
      return;
    }

    this.isLoading = true;
    this.errorMessage = null;

    const email = this.emailControl?.value;
    const password = this.passwordControl?.value;

    this.adminAuthService.login({ email, password }).subscribe({
      next: (response) => {
        this.isLoading = false;
        
        if (response.success) {
          this.session.startAdmin({ ...response, email: response.email ?? email });

          // Redirect to admin dashboard
          this.router.navigate(['/admin/dashboard']);
        } else {
          this.errorMessage = response.message || 'Login failed';
        }
      },
      error: (error) => {
        this.isLoading = false;
        this.errorMessage = error.error?.message || 'An error occurred during login';
        console.error('Login error:', error);
      }
    });
  }
}
