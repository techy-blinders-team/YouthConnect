import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoginRequest, SkOfficialLoginResponse } from '@core/models/auth.model';
import { environment } from '@env/environment';

@Injectable({
  providedIn: 'root'
})
export class SkOfficialAuthService {
  private http = inject(HttpClient);

  login(request: LoginRequest): Observable<SkOfficialLoginResponse> {
    return this.http.post<SkOfficialLoginResponse>(`${environment.apiUrl}/api/admin/auth/sk-official/login`, request);
  }
}
