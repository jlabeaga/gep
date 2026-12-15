import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './core/auth/guards';
import { isCatalogKind } from './features/catalogs/catalog-kind';
import { unsavedChangesGuard } from './core/guards/unsaved-changes.guard';
import { Shell } from './core/layout/shell/shell';
import { SecurityRole } from './core/api';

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
      {
        // :kind arrives as the `kind` input of CatalogPage. The second canMatch function only
        // matches known kinds, so /catalogs/whatever falls through to the not found page.
        path: 'catalogs/:kind',
        canMatch: [
          roleGuard(SecurityRole.ADMIN),
          (_route, segments) => isCatalogKind(segments[1]?.path),
        ],
        loadComponent: () =>
          import('./features/catalogs/catalog-page/catalog-page').then((m) => m.CatalogPage),
        title: $localize`:@@route.catalogs:Catalogs`,
      },
      {
        path: 'employees',
        canMatch: [roleGuard(SecurityRole.MANAGER)],
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./features/employees/employee-list/employee-list').then(
                (m) => m.EmployeeList,
              ),
            title: $localize`:@@route.employees:Employees`,
          },
          {
            // 'new' is declared before ':id': routes match in order
            path: 'new',
            canMatch: [roleGuard(SecurityRole.ADMIN)],
            canDeactivate: [unsavedChangesGuard],
            loadComponent: () =>
              import('./features/employees/employee-form/employee-form').then(
                (m) => m.EmployeeForm,
              ),
            title: $localize`:@@route.newEmployee:New employee`,
          },
          {
            path: ':id',
            canMatch: [roleGuard(SecurityRole.ADMIN)],
            canDeactivate: [unsavedChangesGuard],
            loadComponent: () =>
              import('./features/employees/employee-form/employee-form').then(
                (m) => m.EmployeeForm,
              ),
            title: $localize`:@@route.editEmployee:Edit employee`,
          },
        ],
      },
      {
        path: 'reports',
        canMatch: [roleGuard(SecurityRole.MANAGER)],
        loadComponent: () => import('./features/reports/reports-page').then((m) => m.ReportsPage),
        title: $localize`:@@route.reports:Reports`,
      },
      {
        path: 'timesheets',
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'mine' },
          {
            path: 'mine',
            loadComponent: () =>
              import('./features/timesheets/my-timesheet/my-timesheet').then((m) => m.MyTimesheet),
            canDeactivate: [unsavedChangesGuard],
            // Moving to another week only changes ?week=: run the guard then too
            runGuardsAndResolvers: 'paramsOrQueryParamsChange',
            title: $localize`:@@route.myTimesheet:My timesheet`,
          },
          {
            path: 'review',
            canMatch: [roleGuard(SecurityRole.MANAGER)],
            loadComponent: () =>
              import('./features/timesheets/timesheet-review/timesheet-review').then(
                (m) => m.TimesheetReview,
              ),
            title: $localize`:@@route.timesheetReview:Timesheet review`,
          },
          {
            path: ':id',
            canMatch: [roleGuard(SecurityRole.MANAGER)],
            loadComponent: () =>
              import('./features/timesheets/timesheet-detail/timesheet-detail').then(
                (m) => m.TimesheetDetail,
              ),
            title: $localize`:@@route.timesheet:Timesheet`,
          },
        ],
      },
      {
        path: 'projects',
        canMatch: [roleGuard(SecurityRole.MANAGER)],
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./features/projects/project-list/project-list').then((m) => m.ProjectList),
            title: $localize`:@@route.projects:Projects`,
          },
          {
            path: 'new',
            canMatch: [roleGuard(SecurityRole.ADMIN)],
            canDeactivate: [unsavedChangesGuard],
            loadComponent: () =>
              import('./features/projects/project-form/project-form').then((m) => m.ProjectForm),
            title: $localize`:@@route.newProject:New project`,
          },
          {
            path: ':id/assignments',
            loadComponent: () =>
              import('./features/projects/project-assignments/project-assignments').then(
                (m) => m.ProjectAssignments,
              ),
            title: $localize`:@@route.assignments:Assignments`,
          },
          {
            path: ':id',
            canMatch: [roleGuard(SecurityRole.ADMIN)],
            canDeactivate: [unsavedChangesGuard],
            loadComponent: () =>
              import('./features/projects/project-form/project-form').then((m) => m.ProjectForm),
            title: $localize`:@@route.editProject:Edit project`,
          },
        ],
      },
      {
        path: 'clients',
        canMatch: [roleGuard(SecurityRole.ADMIN)],
        loadComponent: () =>
          import('./features/clients/client-list/client-list').then((m) => m.ClientList),
        title: $localize`:@@route.clients:Clients`,
      },
    ],
  },
  {
    path: '**',
    loadComponent: () => import('./core/layout/not-found/not-found').then((m) => m.NotFound),
    title: $localize`:@@route.notFound:Page not found`,
  },
];
