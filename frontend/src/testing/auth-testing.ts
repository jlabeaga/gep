import { SecurityRole, UserResponse } from '../app/core/api';

/** Test helpers shared by specs that need an authenticated session. */

/** Builds an unsigned JWT whose payload expires `secondsFromNow` seconds from now. */
export function fakeJwt(secondsFromNow = 3600): string {
  const encode = (value: object) =>
    btoa(JSON.stringify(value)).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  const exp = Math.floor(Date.now() / 1000) + secondsFromNow;
  return `${encode({ alg: 'HS256' })}.${encode({ sub: '1', exp })}.signature`;
}

export function fakeUser(role: SecurityRole = SecurityRole.EMPLOYEE): UserResponse {
  return { id: 1, email: 'ana@gep.example', displayName: 'Ana', role };
}

/** Stores a session in localStorage, as AuthStore does after a login. Call before injecting AuthStore. */
export function storeSession(role: SecurityRole = SecurityRole.EMPLOYEE, token = fakeJwt()): void {
  localStorage.setItem('gep.accessToken', token);
  localStorage.setItem('gep.user', JSON.stringify(fakeUser(role)));
}
