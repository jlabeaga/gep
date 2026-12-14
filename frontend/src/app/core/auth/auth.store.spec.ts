import { HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { fakeJwt, fakeUser, storeSession } from '../../../testing/auth-testing';
import { provideHttpTesting } from '../../../testing/http-testing';
import { SecurityRole } from '../api';
import { AuthStore } from './auth.store';

describe('AuthStore', () => {
  let http: HttpTestingController;

  function setup(): AuthStore {
    TestBed.configureTestingModule({
      // provideHttpClientTesting replaces the real backend with HttpTestingController
      providers: [provideHttpTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    return TestBed.inject(AuthStore);
  }

  beforeEach(() => localStorage.clear());
  afterEach(() => http.verify());

  it('starts anonymous', () => {
    const store = setup();

    expect(store.isAuthenticated()).toBe(false);
    expect(store.user()).toBeNull();
  });

  it('logs in, exposes the user through signals and persists the session', () => {
    const store = setup();
    const token = fakeJwt();
    let loggedUser: unknown;

    store.login('ana@gep.example', 'secret').subscribe((user) => (loggedUser = user));
    const request = http.expectOne('/api/auth/login');
    expect(request.request.body).toEqual({ email: 'ana@gep.example', password: 'secret' });
    request.flush({ accessToken: token, expiresAt: '', user: fakeUser(SecurityRole.MANAGER) });

    expect(loggedUser).toEqual(fakeUser(SecurityRole.MANAGER));
    expect(store.isAuthenticated()).toBe(true);
    expect(store.isManager()).toBe(true);
    expect(store.isAdmin()).toBe(false);
    expect(localStorage.getItem('gep.accessToken')).toBe(token);
  });

  it('restores a valid session from localStorage', () => {
    storeSession(SecurityRole.ADMIN);

    const store = setup();

    expect(store.isAuthenticated()).toBe(true);
    expect(store.role()).toBe(SecurityRole.ADMIN);
  });

  it('discards an expired session', () => {
    storeSession(SecurityRole.ADMIN, fakeJwt(-10));

    const store = setup();

    expect(store.isAuthenticated()).toBe(false);
    expect(localStorage.getItem('gep.accessToken')).toBeNull();
  });

  it('applies the role hierarchy', () => {
    storeSession(SecurityRole.MANAGER);
    const store = setup();

    expect(store.hasRole(SecurityRole.EMPLOYEE)).toBe(true);
    expect(store.hasRole(SecurityRole.MANAGER)).toBe(true);
    expect(store.hasRole(SecurityRole.ADMIN)).toBe(false);
  });

  it('logs out and clears the storage', () => {
    storeSession();
    const store = setup();

    store.logout(false);

    expect(store.isAuthenticated()).toBe(false);
    expect(localStorage.getItem('gep.user')).toBeNull();
  });
});
