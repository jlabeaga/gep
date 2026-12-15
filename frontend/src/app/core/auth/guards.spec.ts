import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import {
  ActivatedRouteSnapshot,
  CanMatchFn,
  Route,
  RouterStateSnapshot,
  UrlTree,
  provideRouter,
} from '@angular/router';
import { storeSession } from '../../../testing/auth-testing';
import { SecurityRole } from '../api';
import { authGuard, guestGuard, roleGuard } from './guards';

describe('Route guards', () => {
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideRouter([])] });
  });

  // Functional guards need an injection context to call inject()
  const runAuthGuard = (url: string) =>
    TestBed.runInInjectionContext(() =>
      authGuard({} as ActivatedRouteSnapshot, { url } as RouterStateSnapshot),
    );

  it('authGuard redirects anonymous users to login keeping the return url', () => {
    const result = runAuthGuard('/employees');

    expect(result).toBeInstanceOf(UrlTree);
    expect((result as UrlTree).toString()).toBe('/login?returnUrl=%2Femployees');
  });

  it('authGuard lets logged in users through', () => {
    storeSession();

    expect(runAuthGuard('/employees')).toBe(true);
  });

  it('guestGuard sends logged in users to home', () => {
    storeSession();

    const result = TestBed.runInInjectionContext(() =>
      guestGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot),
    );

    expect((result as UrlTree).toString()).toBe('/');
  });

  it('roleGuard checks the role hierarchy', () => {
    storeSession(SecurityRole.MANAGER);
    const run = (role: SecurityRole) =>
      TestBed.runInInjectionContext(() =>
        roleGuard(role)({} as Route, [], {} as Parameters<CanMatchFn>[2]),
      );

    expect(run(SecurityRole.MANAGER)).toBe(true);
    expect(run(SecurityRole.EMPLOYEE)).toBe(true);
    expect(run(SecurityRole.ADMIN)).toBeInstanceOf(UrlTree);
  });
});
