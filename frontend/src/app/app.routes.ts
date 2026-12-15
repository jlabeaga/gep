import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/auth/guards';
import { Shell } from './core/layout/shell/shell';

/**
 * Top-level routes. Feature pages are lazy loaded with `loadComponent` / `loadChildren`, so each
 * feature is a separate JavaScript chunk downloaded only when the user navigates to it.
 *
 * - `/login` is outside the shell (no menu) and only for anonymous users.
 * - Everything else is inside the shell and requires a session (`authGuard`).
 * - Role-restricted feature routes add `canMatch: [roleGuard(...)]`.
 */
export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
    title: $localize`:@@route.login:Sign in`,
  },
  {
    path: '',
    component: Shell,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        pathMatch: 'full',
        loadComponent: () => import('./features/home/home').then((m) => m.Home),
        title: $localize`:@@route.home:Home`,
      },
      {
        path: 'account/password',
        loadComponent: () =>
          import('./features/auth/change-password/change-password').then((m) => m.ChangePassword),
        title: $localize`:@@route.changePassword:Change password`,
      },
    ],
  },
  {
    path: '**',
    loadComponent: () => import('./core/layout/not-found/not-found').then((m) => m.NotFound),
    title: $localize`:@@route.notFound:Page not found`,
  },
];
