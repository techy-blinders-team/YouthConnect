import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';

export interface PasswordResetResponse {
    success: boolean;
    message: string;
}

export interface TokenValidationResponse {
    valid: boolean;
    message?: string;
}

@Injectable({
    providedIn: 'root'
})
export class PasswordResetService {
    private baseUrl = `${environment.apiUrl}/api/password-reset`;

    constructor(private http: HttpClient) { }

    // Youth User Methods
    forgotPassword(email: string): Observable<PasswordResetResponse> {
        return this.http.post<PasswordResetResponse>(`${this.baseUrl}/forgot-password`, { email });
    }

    resetPassword(token: string, newPassword: string): Observable<PasswordResetResponse> {
        return this.http.post<PasswordResetResponse>(`${this.baseUrl}/reset-password`, { token, newPassword });
    }

    validateToken(token: string): Observable<TokenValidationResponse> {
        return this.http.get<TokenValidationResponse>(`${this.baseUrl}/validate-token?token=${token}`);
    }

    // SK Official Methods
    skOfficialForgotPassword(email: string): Observable<PasswordResetResponse> {
        return this.http.post<PasswordResetResponse>(`${this.baseUrl}/sk-official/forgot-password`, { email });
    }

    skOfficialResetPassword(token: string, newPassword: string): Observable<PasswordResetResponse> {
        return this.http.post<PasswordResetResponse>(`${this.baseUrl}/sk-official/reset-password`, { token, newPassword });
    }

    skOfficialValidateToken(token: string): Observable<TokenValidationResponse> {
        return this.http.get<TokenValidationResponse>(`${this.baseUrl}/sk-official/validate-token?token=${token}`);
    }
}
