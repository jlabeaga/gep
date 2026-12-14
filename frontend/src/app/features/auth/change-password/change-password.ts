import { HttpContext, HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import {
  FormGroupDirective,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { AuthService } from '../../../core/api';
import { SKIP_ERROR_NOTIFICATION } from '../../../core/http/http-context';
import { errorMessage, problemOf } from '../../../core/notifications/error-messages';
import { NotificationService } from '../../../core/notifications/notification.service';
import { fieldsMatch, passwordStrength } from '../../../shared/validators/password.validators';

/**
 * Change password form: shows a cross-field validator (confirmation must match) and how to map a
 * server error onto a specific form control (wrong current password).
 */
@Component({
  selector: 'gep-change-password',
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
  ],
  templateUrl: './change-password.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChangePassword {
  private readonly api = inject(AuthService);
  private readonly notifications = inject(NotificationService);

  protected readonly form = inject(NonNullableFormBuilder).group(
    {
      currentPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, passwordStrength]],
      confirmPassword: ['', Validators.required],
    },
    { validators: fieldsMatch('newPassword', 'confirmPassword') },
  );

  protected readonly saving = signal(false);

  protected submit(formDirective: FormGroupDirective): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const { currentPassword, newPassword } = this.form.getRawValue();
    const context = new HttpContext().set(SKIP_ERROR_NOTIFICATION, true);

    this.api
      .changePassword({ changePasswordRequest: { currentPassword, newPassword } }, 'body', false, {
        context,
      })
      .subscribe({
        next: () => {
          this.saving.set(false);
          // resetForm also clears the "submitted" state, so no error is displayed afterwards
          formDirective.resetForm();
          this.notifications.success(
            $localize`:@@changePassword.success:Your password has been changed.`,
          );
        },
        error: (error: HttpErrorResponse) => {
          this.saving.set(false);
          if (problemOf(error)?.code === 'CURRENT_PASSWORD_INVALID') {
            // Server-side validation shown next to the field, like any client-side error
            this.form.controls.currentPassword.setErrors({ incorrect: true });
          } else {
            this.notifications.error(errorMessage(error));
          }
        },
      });
  }
}
