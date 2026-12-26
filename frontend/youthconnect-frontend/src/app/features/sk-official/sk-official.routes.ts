import { Routes } from '@angular/router';

export const skOfficialRoutes: Routes = [
    {
        path: 'dashboard',
        loadComponent: () =>
            import('./dashboard/dashboard').then(move => move.Dashboard),
        title: 'SK Official Dashboard - YouthConnect'
    },
    {
        path: 'events',
        loadComponent: () =>
            import('./events/events').then(m => m.Events),
        title: 'SK Official Events - YouthConnect'
    },
    {
        path: 'events/:eventId',
        loadComponent: () =>
            import('./events/event-details/event-details').then(m => m.EventDetailsPage),
        title: 'Event Details - YouthConnect'
    },
    {
        path: 'concerns',
        loadComponent: () =>
            import('./concerns/concerns').then(move => move.Concerns),
        title: 'Concerns - YouthConnect'
    },
    {
        path: 'concerns/update/:concernId',
        loadComponent: () =>
            import('./concerns/update-concern/update-concern').then(move => move.UpdateConcern),
        title: 'Update Concern - YouthConnect'
    },
    {
        path: 'youth-profiling',
        loadComponent: () =>
            import('./youth-profiling/youth-profiling').then(move => move.YouthProfiling),
        title: 'Youth Profiling - YouthConnect'
    },
    {
        path: 'task-tracker',
        loadComponent: () =>
            import('./task-tracker/task-tracker').then(move => move.TaskTracker),
        title: 'Task Tracker - YouthConnect'
    },
    {
        path: '', redirectTo: 'dashboard', pathMatch: 'full'
    },
];
