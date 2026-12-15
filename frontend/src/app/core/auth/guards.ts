import { inject } from '@angular/core';
import { CanActivateFn, CanMatchFn, Router } from '@angular/router';
import { SecurityRole } from '../api';
import { AuthStore } from './auth.store';

/**
 * Functional route guards. They return `true` to continue or a `UrlTree` to redirect.
 * They are a UX feature (hide pages the user cannot use); the real protection is in the backend.
 */

/** Only for logged in users; others go to the login page and come back afterwards. */
export const authGuard: CanActivateFn = (_route, state) => {
  if (inject(AuthStore).isAuthenticated()) {
    return true;
  }
  return inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};

/** The login page is only for anonymous users. */
export const guestGuard: CanActivateFn = () =>
  inject(AuthStore).isAuthenticated() ? inject(Router).createUrlTree(['/']) : true;

/**
 * Only for users with `role` (or a higher one). A `CanMatch` guard: when it fails, the router
 * doesn't even download the lazy-loaded code of the route.
 */
export function roleGuard(role: SecurityRole): CanMatchFn {
  return () => (inject(AuthStore).hasRole(role) ? true : inject(Router).createUrlTree(['/']));
}
