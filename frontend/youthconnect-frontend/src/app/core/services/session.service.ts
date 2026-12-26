import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import {
  AdminLoginResponse, LoginResponse, RegistrationResponse, SkOfficialLoginResponse
} from '@core/models/auth.model';
import { UserRole } from '@core/models/user-role.model';

export interface SkOfficialSession {
  adminId: number;
  name: string;
  email: string;
}

const TOKEN_KEY = 'auth_token';
const ROLE_KEY = 'auth_role';
const YOUTH_KEY = 'auth_user';
const SK_OFFICIAL_ID_KEY = 'sk_official_id';
const SK_OFFICIAL_NAME_KEY = 'sk_official_name';
const SK_OFFICIAL_EMAIL_KEY = 'sk_official_email';
const ADMIN_EMAIL_KEY = 'admin_email';

// Written by earlier versions of the app, removed together with the session
const LEGACY_KEYS = ['token', 'adminId', 'auth_name', 'admin_id'];

const ROLE_BY_ID: Record<number, UserRole> = {
  1: 'youth',
  2: 'sk-official',
  3: 'admin'
};

/**
 * The only place that reads and writes the logged-in account in browser storage.
 */
@Injectable({
  providedIn: 'root'
})
export class SessionService {
  private readonly youthSubject = new BehaviorSubject<LoginResponse | null>(this.readYouth());

  /** The logged-in youth, or null while nobody or another role is logged in. */
  readonly youth$ = this.youthSubject.asObservable();

  get token(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  get role(): UserRole | null {
    return localStorage.getItem(ROLE_KEY) as UserRole | null;
  }

  get youth(): LoginResponse | null {
    return this.youthSubject.value;
  }

  get skOfficial(): SkOfficialSession {
    return {
      adminId: Number(localStorage.getItem(SK_OFFICIAL_ID_KEY)),
      name: localStorage.getItem(SK_OFFICIAL_NAME_KEY) || 'SK Official',
      email: localStorage.getItem(SK_OFFICIAL_EMAIL_KEY) ?? ''
    };
  }

  get adminEmail(): string {
    return localStorage.getItem(ADMIN_EMAIL_KEY) ?? '';
  }

  isActive(): boolean {
    const expiry = this.token ? this.readExpiry(this.token) : null;
    return expiry !== null && expiry * 1000 > Date.now();
  }

  startYouth(account: LoginResponse | RegistrationResponse): void {
    this.start(ROLE_BY_ID[account.roleId ?? 0] ?? 'youth', account.token);
    localStorage.setItem(YOUTH_KEY, JSON.stringify(account));
    this.youthSubject.next(account);
  }

  startSkOfficial(account: SkOfficialLoginResponse): void {
    this.start('sk-official', account.token);
    this.updateSkOfficial({
      adminId: account.adminId ?? 0,
      name: `${account.firstName ?? ''} ${account.lastName ?? ''}`.trim(),
      email: account.email ?? ''
    });
  }

  updateSkOfficial(official: SkOfficialSession): void {
    localStorage.setItem(SK_OFFICIAL_ID_KEY, official.adminId.toString());
    localStorage.setItem(SK_OFFICIAL_NAME_KEY, official.name);
    localStorage.setItem(SK_OFFICIAL_EMAIL_KEY, official.email);
  }

  startAdmin(account: AdminLoginResponse): void {
    this.start('admin', account.token);
    localStorage.setItem(ADMIN_EMAIL_KEY, account.email ?? '');
  }

  clear(): void {
    [
      TOKEN_KEY, ROLE_KEY, YOUTH_KEY, SK_OFFICIAL_ID_KEY, SK_OFFICIAL_NAME_KEY,
      SK_OFFICIAL_EMAIL_KEY, ADMIN_EMAIL_KEY, ...LEGACY_KEYS
    ].forEach(key => localStorage.removeItem(key));
    this.youthSubject.next(null);
  }

  private start(role: UserRole, token?: string): void {
    // Drop the previous account so its details never mix with the new one
    this.clear();
    localStorage.setItem(ROLE_KEY, role);
    if (token) {
      localStorage.setItem(TOKEN_KEY, token);
    }
  }

  private readYouth(): LoginResponse | null {
    try {
      return JSON.parse(localStorage.getItem(YOUTH_KEY) ?? 'null');
    } catch {
      return null;
    }
  }

  private readExpiry(token: string): number | null {
    try {
      const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      const { exp } = JSON.parse(atob(payload)) as { exp?: number };
      return exp ?? null;
    } catch {
      return null;
    }
  }
}
