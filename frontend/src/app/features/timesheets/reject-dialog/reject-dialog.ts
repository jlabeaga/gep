import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Observable } from 'rxjs';

/** Asks for the reason of a rejection; closes with the reason, or undefined if cancelled. */
@Component({
  selector: 'gep-reject-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  template: `
    <h2 mat-dialog-title i18n="@@timesheets.rejectTitle">Reject timesheet</h2>
    <form [formGroup]="form" (ngSubmit)="confirm()" novalidate>
      <mat-dialog-content>
        <mat-form-field class="reason">
          <mat-label i18n="@@timesheets.rejectReason">Reason for the employee</mat-label>
          <textarea matInput formControlName="reason" rows="4" cdkFocusInitial></textarea>
          <mat-hint align="end">{{ form.controls.reason.value.length }} / 500</mat-hint>
          @if (form.controls.reason.hasError('required')) {
            <mat-error i18n="@@validation.required">This field is required</mat-error>
          }
        </mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close i18n="@@common.cancel">Cancel</button>
        <button mat-flat-button type="submit" i18n="@@timesheets.reject">Reject</button>
      </mat-dialog-actions>
    </form>
  `,
  styles: `
    .reason {
      width: min(480px, 80vw);
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RejectDialog {
  private readonly dialogRef = inject(MatDialogRef<RejectDialog, string>);

  protected readonly form = inject(NonNullableFormBuilder).group({
    reason: ['', [Validators.required, Validators.maxLength(500)]],
  });

  protected confirm(): void {
    const reason = this.form.controls.reason.value.trim();
    if (!reason) {
      this.form.controls.reason.setErrors({ required: true });
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(reason);
  }
}

export function openRejectDialog(dialog: MatDialog): Observable<string | undefined> {
  return dialog.open<RejectDialog, void, string>(RejectDialog).afterClosed();
}
