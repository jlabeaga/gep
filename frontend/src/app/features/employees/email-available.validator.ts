import { HttpContext } from '@angular/common/http';
import { AbstractControl, AsyncValidatorFn, ValidationErrors } from '@angular/forms';
import { Observable, catchError, map, of, switchMap, timer } from 'rxjs';
import { EmployeesService } from '../../core/api';
import { SKIP_ERROR_NOTIFICATION, SKIP_LOADING } from '../../core/http/http-context';

/** Wait after the last keystroke before asking the server. */
export const EMAIL_CHECK_DEBOUNCE_MS = 400;

/**
 * Asynchronous validator: asks the backend whether another employee already uses the email.
 *
 * - Angular runs async validators only when the sync ones pass (no request for "ana@").
 * - Each new value unsubscribes from the previous validation Observable, so `timer` + `switchMap`
 *   works as a debounce: only the last value, 400 ms after the user stops typing, hits the API.
 * - While it runs, the control's status is PENDING (the template shows a spinner).
 * - A failed check doesn't block the form: the backend validates again when saving.
 *
 * @param excludedId the employee being edited, whose own email is of course "available"
 */
export function emailAvailableValidator(
  api: EmployeesService,
  excludedId: () => number | undefined,
): AsyncValidatorFn {
  const context = new HttpContext().set(SKIP_LOADING, true).set(SKIP_ERROR_NOTIFICATION, true);

  return (control: AbstractControl): Observable<ValidationErrors | null> =>
    timer(EMAIL_CHECK_DEBOUNCE_MS).pipe(
      switchMap(() =>
        api.checkEmployeeEmail(
          { email: control.value as string, excludeId: excludedId() },
          'body',
          false,
          { context },
        ),
      ),
      map((result) => (result.available ? null : { emailTaken: true })),
      catchError(() => of(null)),
    );
}
