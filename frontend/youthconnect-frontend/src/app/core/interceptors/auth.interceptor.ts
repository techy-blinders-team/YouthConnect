import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '@core/services/auth.service';
import { SessionService } from '@core/services/session.service';
import { tap } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
    const session = inject(SessionService);
    const auth = inject(AuthService);
    const token = session.token;

    if (!token) {
        return next(req);
    }

    return next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })).pipe(
        tap({
            error: (error: HttpErrorResponse) => {
                // The login expired or the account was deactivated. Ignore late replies to an earlier login
                if (error.status === 401 && session.token === token) {
                    auth.logout();
                }
            }
        })
    );
};
