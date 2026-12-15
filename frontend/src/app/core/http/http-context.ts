import { HttpContextToken } from '@angular/common/http';

/**
 * Per-request flags for the interceptors. A request opts out with
 * `{ context: new HttpContext().set(SKIP_LOADING, true) }`.
 */

/** Don't show the global progress bar (e.g. background checks like async validators). */
export const SKIP_LOADING = new HttpContextToken<boolean>(() => false);

/** Don't show the global error snackbar: the caller displays the error itself. */
export const SKIP_ERROR_NOTIFICATION = new HttpContextToken<boolean>(() => false);
