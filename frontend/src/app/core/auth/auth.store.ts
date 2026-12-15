import { HttpContext } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, map, tap } from 'rxjs';
import { AuthService, SecurityRole, UserResponse } from '../api';
import { SKIP_ERROR_NOTIFICATION } from '../http/http-context';
import { millisUntilExpiry } from './jwt';

const TOKEN_KEY = 'gep.accessToken';
const USER_KEY = 'gep.user';

/** Higher number = more privileges. Mirrors the backend RoleHierarchy (ADMIN > MANAGER > EMPLOYEE). */
const ROLE_LEVEL: Record<SecurityRole, number> = {
  [SecurityRole.EMPLOYEE]: 1,
  [SecurityRole.MANAGER]: 2,
  [SecurityRole.ADMIN]: 3,
};

interface AuthState {
  token: string | null;
  user: UserResponse | null;
}

/**
 * Single source of truth of the authenticated session, built with signals.
 *
 * - `state` is a private writable signal; components only see read-only `computed` signals.
 * - Anything that depends on the user (menus, guards, the *gepHasRole directive) reads these
 *   signals and updates automatically on login/logout, without events or manual subscriptions.
 * - The token is persisted in localStorage so a page reload keeps the session. This is simple but
 *   exposed to XSS: see docs/adr/0004-jwt-access-token-in-local-storage.md for the trade-off.
 */
@Injectable({ providedIn: 'root' })
export class AuthStore {
  private readonly api = inject(AuthService);
  private readonly router = inject(Router);

  private readonly state = signal<AuthState>(this.restore());
  private expiryTimer: ReturnType<typeof setTimeout> | undefined;

  readonly user = computed(() => this.state().user);
  readonly token = computed(() => this.state().token);
  readonly isAuthenticated = computed(() => this.state().token !== null);
  readonly role = computed(() => this.state().user?.role ?? null);
  readonly isAdmin = computed(() => this.hasRole(SecurityRole.ADMIN));
  readonly isManager = computed(() => this.hasRole(SecurityRole.MANAGER));

  constructor() {
    const token = this.state().token;
    if (token) {
      this.scheduleExpiry(token);
    }
  }

  /**
   * Logs in and stores the session. Errors are not shown by the global error interceptor
   * (SKIP_ERROR_NOTIFICATION): the login page displays them next to the form.
   */
  login(email: string, password: string): Observable<UserResponse> {
    const context = new HttpContext().set(SKIP_ERROR_NOTIFICATION, true);
    return this.api.login({ loginRequest: { email, password } }, 'body', false, { context }).pipe(
      tap((response) => this.setSession(response.accessToken, response.user)),
      map((response) => response.user),
    );
  }

  logout(navigateToLogin = true): void {
    clearTimeout(this.expiryTimer);
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this.state.set({ token: null, user: null });
    if (navigateToLogin) {
      void this.router.navigate(['/login']);
    }
  }

  /** True when the user's role is `required` or a higher one. */
  hasRole(required: SecurityRole): boolean {
    const role = this.state().user?.role;
    return role !== undefined && ROLE_LEVEL[role] >= ROLE_LEVEL[required];
  }

  private setSession(token: string, user: UserResponse): void {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    this.state.set({ token, user });
    this.scheduleExpiry(token);
  }

  /** Without refresh tokens, the session simply ends when the access token expires. */
  private scheduleExpiry(token: string): void {
    clearTimeout(this.expiryTimer);
    this.expiryTimer = setTimeout(() => this.logout(), millisUntilExpiry(token));
  }

  private restore(): AuthState {
    const token = localStorage.getItem(TOKEN_KEY);
    const user = localStorage.getItem(USER_KEY);
    if (!token || !user || millisUntilExpiry(token) <= 0) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      return { token: null, user: null };
    }
    return { token, user: JSON.parse(user) as UserResponse };
  }
}
