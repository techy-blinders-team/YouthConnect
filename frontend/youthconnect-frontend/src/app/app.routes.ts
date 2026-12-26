import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';
import { authRoutes } from './features/auth/auth.routes';

export const routes: Routes = [

    // Public Website Routing
    {
        path: '',
        loadComponent: () =>
            import('./features/public/landing-page/landing-page').
                then(move => move.LandingPage),
        title: 'YouthConnect'
    },

    {
        path: 'about',
        loadComponent: () =>
            import('./features/public/redirect/about-redirect').then(move => move.AboutRedirect),
        title: 'About Us - YouthConnect'
    },

    {
        path: 'leaders',
        loadComponent: () =>
            import('./features/public/redirect/leaders-redirect').then(move => move.LeadersRedirect),
        title: 'Leaders - YouthConnect'
    },

    {
        path: 'projects',
        loadComponent: () =>
            import('./features/public/redirect/projects-redirect').then(move => move.ProjectsRedirect),
        title: 'Projects - YouthConnect'
    },

    // Before the portals, because some of these paths start with 'sk-official'
    ...authRoutes,

    // User Role Youth Routes
    {
        path: 'youth',
        canActivate: [authGuard, roleGuard],
        data: { roles: ['youth'] },
        loadComponent: () =>
            import('./features/youth/layout/youth-layout/youth-layout').then(m => m.YouthLayout),
        loadChildren: () => import('./features/youth/youth.routes').then(m => m.youthRoutes),
    },

    // SK Official Routes
    {
        path: 'sk-official',
        canActivate: [authGuard, roleGuard],
        data: { roles: ['sk-official'] },
        loadComponent: () => import('./features/sk-official/layout/sk-official-layout/sk-official-layout').then(m => m.SkOfficialLayout),
        loadChildren: () => import('./features/sk-official/sk-official.routes').then(m => m.skOfficialRoutes),
    },

    // Admin Routes
    {
        path: 'admin',
        canActivate: [authGuard, roleGuard],//comment this for development
        data: { roles: ['admin'] },
        loadComponent: () =>
            import('./features/admin/layout/administrator-layout/administrator-layout').then(m => m.AdministratorLayout),
        loadChildren: () => import('./features/admin/admin.routes').then(m => m.adminRoutes),
    },

    // Wildcard route for 404 - must be last
    {
        path: '**',
        redirectTo: '',
        pathMatch: 'full'
    }

];
