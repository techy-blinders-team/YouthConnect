import { Route, Routes } from '@angular/router';
import { routes } from './app.routes';

/** Loads every lazy route and lists the full path of each page. */
async function pagePaths(list: Routes, parent = ''): Promise<string[]> {
  const paths: string[] = [];
  for (const route of list) {
    const path = [parent, route.path].filter(Boolean).join('/');
    expect(await loadComponent(route))
      .withContext(path)
      .toBeTruthy();

    const children = route.loadChildren ? ((await route.loadChildren()) as Routes) : null;
    paths.push(...(children ? await pagePaths(children, path) : [path]));
  }
  return paths;
}

async function loadComponent(route: Route): Promise<unknown> {
  return route.redirectTo !== undefined || route.loadComponent?.();
}

describe('routes', () => {
  it('should lead to every page', async () => {
    expect(await pagePaths(routes)).toEqual([
      '',
      'about',
      'leaders',
      'projects',
      'login',
      'administrator/login',
      'sk-official/login',
      'sign-up',
      'forgot-password',
      'reset-password',
      'sk-official/forgot-password',
      'sk-official/reset-password',
      'youth/dashboard',
      'youth/create-concern',
      'youth/concern/:concernId',
      'youth/events',
      'youth/notifications',
      'youth/concerns/:concernId',
      'youth',
      'sk-official/dashboard',
      'sk-official/events',
      'sk-official/events/:eventId',
      'sk-official/concerns',
      'sk-official/concerns/update/:concernId',
      'sk-official/youth-profiling',
      'sk-official/task-tracker',
      'sk-official',
      'admin/dashboard',
      'admin/backup-restore',
      'admin/manage-sk-official',
      'admin/manage-sk-officials',
      'admin/manage-youth-member',
      'admin/system-control',
      'admin/system-statistics',
      'admin/manage-administrator',
      'admin',
      '**',
    ]);
  });

  it('should keep the portals behind their own role', () => {
    for (const role of ['youth', 'sk-official', 'admin']) {
      const portal = routes.find((route) => route.path === role);
      expect(portal?.data).toEqual({ roles: [role] });
      expect(portal?.canActivate?.length).toBe(2);
    }
  });
});
