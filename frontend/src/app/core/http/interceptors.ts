import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, finalize, throwError } from 'rxjs';
import { AuthStore } from '../auth/auth.store';
import { NotificationService } from '../notifications/notification.service';
import { errorMessage } from '../notifications/error-messages';
import { SKIP_ERROR_NOTIFICATION, SKIP_LOADING } from './http-context';
import { LoadingService } from './loading.service';

/**
 * Functional interceptors (Angular 15+): plain functions instead of classes. They run in an
 * injection context, so `inject()` works. Registered in app.config.ts in this order:
 * loading → auth → error. Requests go through them top-down, responses bottom-up.
 */

const isApiRequest = (url: string) => url.startsWith('/api/');

/** Adds `Authorization: Bearer <token>` to API calls when the user is logged in. */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const token = inject(AuthStore).token();
  if (!token || !isApiRequest(request.url)) {
    return next(request);
  }
  // Requests are immutable: clone them to add headers
  return next(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
};

/** Shows the global progress bar while any request is in flight. */
export const loadingInterceptor: HttpInterceptorFn = (request, next) => {
  if (request.context.get(SKIP_LOADING)) {
    return next(request);
  }
  const loading = inject(LoadingService);
  loading.start();
  return next(request).pipe(finalize(() => loading.stop()));
};

/**
 * Central error handling:
 * - 401 on an authenticated call: the session expired or the token is invalid → log out.
 * - Other errors: show a translated message in a snackbar, unless the caller opted out.
 * The error is always re-thrown so callers can still react to it.
 */
export const errorInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthStore);
  const router = inject(Router);
  const notifications = inject(NotificationService);

  return next(request).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        if (error.status === 401 && auth.isAuthenticated()) {
          auth.logout(false);
          void router.navigate(['/login'], { queryParams: { returnUrl: router.url } });
          notifications.error(
            $localize`:@@error.sessionExpired:Your session has expired. Please log in again.`,
          );
        } else if (!request.context.get(SKIP_ERROR_NOTIFICATION)) {
          notifications.error(errorMessage(error));
        }
      }
      return throwError(() => error);
    }),
  );
};
