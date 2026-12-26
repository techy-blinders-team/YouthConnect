import { Routes } from '@angular/router';

export const adminRoutes: Routes = [
    {
        path: 'dashboard',
        loadComponent: () =>
            import('./administrator-dashboard/administrator-dashboard').then(move => move.AdministratorDashboard),
        title: 'Admin Dashboard - YouthConnect'
    },
    {
        path: 'backup-restore',
        loadComponent: () =>
            import('./backup-restore/backup-restore').then(move => move.BackupRestore),
        title: 'Backup & Restore - YouthConnect'
    },
    {
        path: 'manage-sk-official',
        loadComponent: () =>
            import('./manage-sk-officials/manage-sk-officials').then(move => move.ManageSkOfficials),
        title: 'Manage SK Officials - YouthConnect'
    },
    {
        path: 'manage-sk-officials',
        loadComponent: () =>
            import('./manage-sk-officials/manage-sk-officials').then(move => move.ManageSkOfficials),
        title: 'Manage SK Officials - YouthConnect'
    },
    {
        path: 'manage-youth-member',
        loadComponent: () =>
            import('./manage-youth-member/manage-youth-member').then(move => move.ManageYouthMember),
        title: 'Manage Youth Members - YouthConnect'
    },
    {
        path: 'system-control',
        loadComponent: () =>
            import('./system-control/system-control').then(move => move.SystemControl),
        title: 'System Control - YouthConnect'
    },
    {
        path: 'system-statistics',
        loadComponent: () =>
            import('./system-statistics/system-statistics').then(move => move.SystemStatistics),
        title: 'System Statistics - YouthConnect'
    },
    {
        path: 'manage-administrator',
        loadComponent: () =>
            import('./manage-administrator/manage-administrator').then(move => move.ManageAdministrator),
        title: 'Manage Administrators - YouthConnect'
    },
    {
        path: '', redirectTo: 'dashboard', pathMatch: 'full'
    },
];
