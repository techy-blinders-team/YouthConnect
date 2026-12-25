import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, startWith, tap } from 'rxjs';
import { SessionService, SkOfficialSession } from '@core/services/session.service';
import { SkOfficialManagementService } from '@core/services/sk-official-management.service';

@Injectable({
  providedIn: 'root'
})
export class SkOfficialProfileService {
  private session = inject(SessionService);
  private skOfficialService = inject(SkOfficialManagementService);

  /** Emits the profile saved at login, then the up-to-date one from the backend. */
  getProfile(): Observable<SkOfficialSession> {
    const saved = this.session.skOfficial;

    return this.skOfficialService.getSkOfficials().pipe(
      map(officials => officials.find(official => official.adminId === saved.adminId)
        ?? officials.find(official => official.email === saved.email)),
      map(official => official ? {
        adminId: official.adminId,
        name: `${official.firstName} ${official.lastName}`.trim(),
        email: official.email
      } : saved),
      tap(profile => this.session.updateSkOfficial(profile)),
      catchError(error => {
        console.error('Error loading SK Official profile:', error);
        return of(saved);
      }),
      startWith(saved)
    );
  }
}
