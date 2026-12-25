import { Component, inject } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { SkOfficialAuthService } from '../services/sk-official-auth.service';
import { SessionService } from '@core/services/session.service';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-sk-official-login',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule, RouterModule],
  templateUrl: './sk-official-login.html',
  styleUrl: './sk-official-login.scss',
})
export class SkOfficialLogin {
  private formBuilder = inject(FormBuilder);
  private skOfficialAuthService = inject(SkOfficialAuthService);
  private session = inject(SessionService);
  private router = inject(Router);

  loginForm: FormGroup;
  isLoading = false;
  errorMessage = '';
  showPassword = false;

  constructor() {
    this.loginForm = this.formBuilder.group({
      email: ['', {
        validators: [Validators.required, Validators.email, Validators.maxLength(50)],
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

  togglePasswordVisibility() {
    this.showPassword = !this.showPassword;
  }

  login(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    const email = this.emailControl?.value;
    const password = this.passwordControl?.value;

    const skOfficialData = {
      email: email,
      password: password
    };

    const minDisplayTime = new Promise(resolve => setTimeout(resolve, 1000));

    this.skOfficialAuthService.login(skOfficialData).subscribe({
      next: (response) => {
        minDisplayTime.then(() => {
          this.isLoading = false;

          if (response.success) {
            this.loginForm.reset();

            this.session.startSkOfficial(response);
            this.router.navigate(['/sk-official/dashboard']);
          } else {
            this.errorMessage = response.message ?? 'Login failed. Please try again.';
          }
        });
      },
      error: (err: HttpErrorResponse) => {
        minDisplayTime.then(() => {
          this.isLoading = false;

          if (err.error && err.error.message) {
            this.errorMessage = err.error.message;
          } else {
            switch (err.status) {
              case 401:
                this.errorMessage = 'Invalid email or password.';
                break;
              case 403:
                this.errorMessage = "You don't have permission to access this.";
                break;
              case 404:
                this.errorMessage = 'Account not found.';
                break;
              case 500:
                this.errorMessage = 'Server error. Please try again later.';
                break;
              default:
                this.errorMessage = 'Login failed. Please check your connection.';
            }
          }
        });
      }
    });
  }
}
