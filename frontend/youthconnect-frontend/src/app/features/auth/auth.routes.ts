import { Routes } from '@angular/router';
import { guestGuard } from '@core/guards/guest.guard';

export const authRoutes: Routes = [
    {
        path: 'login',
        loadComponent: () =>
            import('./login-page/login-page').then(move => move.LoginPage),
        title: 'Login - YouthConnect',
        canActivate: [guestGuard]
    },

    // Administrator Login Route
    {
        path: 'administrator/login',
        loadComponent: () =>
            import('./administrator-login/administrator-login').then(move => move.AdministratorLogin),
        title: 'Administrator Login - YouthConnect',
        canActivate: [guestGuard]
    },

    // SK Official Login Route
    {
        path: 'sk-official/login',
        loadComponent: () =>
            import('./sk-official-login/sk-official-login').then(move => move.SkOfficialLogin),
        title: 'SK Official Login - YouthConnect',
        canActivate: [guestGuard]
    },

    {
        path: 'sign-up',
        loadComponent: () =>
            import('./sign-up-page/sign-up-page').then(move => move.SignUpPage),
        title: 'Sign Up - YouthConnect',
        canActivate: [guestGuard]
    },

    // Forgot Password Routes
    {
        path: 'forgot-password',
        loadComponent: () =>
            import('./forgot-password/forgot-password').then(move => move.ForgotPasswordPage),
        title: 'Forgot Password - YouthConnect',
        canActivate: [guestGuard]
    },

    {
        path: 'reset-password',
        loadComponent: () =>
            import('./reset-password/reset-password').then(move => move.ResetPasswordPage),
        title: 'Reset Password - YouthConnect',
        canActivate: [guestGuard]
    },

    {
        path: 'sk-official/forgot-password',
        loadComponent: () =>
            import('./sk-forgot-password/sk-forgot-password').then(move => move.SkForgotPasswordPage),
        title: 'SK Official Forgot Password - YouthConnect',
        canActivate: [guestGuard]
    },

    {
        path: 'sk-official/reset-password',
        loadComponent: () =>
            import('./sk-reset-password/sk-reset-password').then(move => move.SkResetPasswordPage),
        title: 'SK Official Reset Password - YouthConnect',
        canActivate: [guestGuard]
    },
];
