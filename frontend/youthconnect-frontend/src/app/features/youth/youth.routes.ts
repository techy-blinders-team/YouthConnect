import { Routes } from '@angular/router';

export const youthRoutes: Routes = [
    {
        path: 'dashboard',
        loadComponent: () =>
            import('./dashboard/dashboard').then(move => move.Dashboard),
        title: 'Dashboard - YouthConnect'
    },
    {
        path: 'create-concern',
        loadComponent: () =>
            import('./concerns/create-concern/create-concern').then(move => move.CreateConcern),
        title: 'Create Concern - YouthConnect'
    },
    {
        path: 'concern/:concernId',
        loadComponent: () =>
            import('./concerns/youth-concern-detail/youth-concern-detail').then(m => m.YouthConcernDetail),
        title: 'Concern Details - YouthConnect'
    },
    {
        path: 'events',
        loadComponent: () =>
            import('./events/events').then(move => move.EventPage),
        title: 'Events - YouthConnect'
    },
    {
        path: 'notifications',
        loadComponent: () =>
            import('./notifications/notifications').then(move => move.NotificationPage),
        title: 'Notifications - YouthConnect'
    },
    {
        path: 'concerns/:concernId',
        loadComponent: () =>
            import('./concerns/create-concern/create-concern').then(move => move.CreateConcern),
        title: 'Concern - YouthConnect'
    },
    {
        path: '', redirectTo: 'dashboard', pathMatch: 'full'
    },
];
