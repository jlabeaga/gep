/**
 * Minimal JWT helper. The browser can read (not verify) the payload of a JWT: it is base64url
 * encoded JSON. We only use it to know when the token expires; the backend validates the signature.
 */
export interface JwtPayload {
  sub: string;
  exp: number;
  roles?: string[];
}

export function decodeJwt(token: string): JwtPayload | null {
  const payload = token.split('.')[1];
  if (!payload) {
    return null;
  }
  try {
    const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
    const json = decodeURIComponent(
      atob(base64)
        .split('')
        .map((char) => '%' + char.charCodeAt(0).toString(16).padStart(2, '0'))
        .join(''),
    );
    return JSON.parse(json) as JwtPayload;
  } catch {
    return null;
  }
}

/** Milliseconds until the token expires (negative or zero when already expired). */
export function millisUntilExpiry(token: string, now = Date.now()): number {
  const payload = decodeJwt(token);
  return payload ? payload.exp * 1000 - now : 0;
}
