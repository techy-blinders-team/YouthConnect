import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { LoginRequest, LoginResponse, RegistrationRequest, RegistrationResponse } from '@core/models/auth.model';
import { UserRole } from '@core/models/user-role.model';
import { environment } from '@env/environment';
import { SessionService } from './session.service';

const DASHBOARD_BY_ROLE: Record<UserRole, string> = {
    'youth': '/youth/dashboard',
    'sk-official': '/sk-official/dashboard',
    'admin': '/admin/dashboard'
};

const LOGIN_BY_ROLE: Record<UserRole, string> = {
    'youth': '/login',
    'sk-official': '/sk-official/login',
    'admin': '/administrator/login'
};

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private http = inject(HttpClient);
    private router = inject(Router);
    private session = inject(SessionService);
    private readonly apiUrl = `${environment.apiUrl}/api/auth`;

    isLoggedIn(): boolean {
        return this.session.isActive();
    }

    getUserRole(): UserRole | null {
        return this.session.role;
    }

    getCurrentUser(): LoginResponse | null {
        return this.session.youth;
    }

    login(request: LoginRequest): Observable<LoginResponse> {
        return this.http.post<LoginResponse>(`${this.apiUrl}/login`, request).pipe(
            tap(response => this.startSession(response))
        );
    }

    register(request: RegistrationRequest): Observable<RegistrationResponse> {
        // Without a token the user logs in manually after registration
        return this.http.post<RegistrationResponse>(`${this.apiUrl}/register`, request).pipe(
            tap(response => this.startSession(response))
        );
    }

    logout(): void {
        const role = this.session.role ?? 'youth';
        this.session.clear();
        this.router.navigate([LOGIN_BY_ROLE[role]]);
    }

    redirectByRole(role: UserRole): void {
        this.router.navigate([DASHBOARD_BY_ROLE[role]]);
    }

    private startSession(response: LoginResponse | RegistrationResponse): void {
        if (response.success && response.token) {
            this.session.startYouth(response);
        }
    }
}
