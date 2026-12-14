import { Routes } from '@angular/router';
import { Shell } from './core/layout/shell/shell';

/**
 * Top-level routes. Feature pages are lazy loaded with `loadComponent` / `loadChildren`, so each
 * feature is a separate JavaScript chunk downloaded only when the user navigates to it.
 */
export const routes: Routes = [
  {
    path: '',
    component: Shell,
    children: [
      {
        path: '',
        pathMatch: 'full',
        loadComponent: () => import('./features/home/home').then((m) => m.Home),
        title: $localize`:@@route.home:Home`,
      },
    ],
  },
  {
    path: '**',
    loadComponent: () => import('./core/layout/not-found/not-found').then((m) => m.NotFound),
    title: $localize`:@@route.notFound:Page not found`,
  },
];
