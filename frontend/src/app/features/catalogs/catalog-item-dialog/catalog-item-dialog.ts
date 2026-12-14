import { HttpContext, HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { CatalogItemResponse } from '../../../core/api';
import { SKIP_ERROR_NOTIFICATION } from '../../../core/http/http-context';
import { errorMessage, problemOf } from '../../../core/notifications/error-messages';
import { NotificationService } from '../../../core/notifications/notification.service';
import { CatalogApi } from '../catalog-api';

export interface CatalogItemDialogData {
  api: CatalogApi;
  /** Name of one entry ("Department"), for the title. */
  singular: string;
  /** Entry to edit; none to create a new one. */
  item?: CatalogItemResponse;
}

/** Same rule as the backend Code value object (it upper-cases, so lower case is accepted). */
export const CODE_PATTERN = /^[A-Za-z0-9][A-Za-z0-9_-]{1,19}$/;

/**
 * Create/edit form inside a MatDialog. The dialog saves by itself and closes with the saved entry,
 * so the caller only has to refresh its list.
 */
@Component({
  selector: 'gep-catalog-item-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
  ],
  templateUrl: './catalog-item-dialog.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CatalogItemDialog {
  protected readonly data = inject<CatalogItemDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef =
    inject<MatDialogRef<CatalogItemDialog, CatalogItemResponse>>(MatDialogRef);
  private readonly notifications = inject(NotificationService);

  protected readonly form = inject(NonNullableFormBuilder).group({
    code: [this.data.item?.code ?? '', [Validators.required, Validators.pattern(CODE_PATTERN)]],
    name: [this.data.item?.name ?? '', [Validators.required, Validators.maxLength(100)]],
  });

  protected readonly saving = signal(false);

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const { item, api } = this.data;
    const request = { ...this.form.getRawValue(), version: item?.version };
    const context = new HttpContext().set(SKIP_ERROR_NOTIFICATION, true);
    const save$ = item ? api.update(item.id, request, context) : api.create(request, context);

    save$.subscribe({
      next: (saved) => this.dialogRef.close(saved),
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        if (problemOf(error)?.code === 'CODE_DUPLICATED') {
          this.form.controls.code.setErrors({ duplicated: true });
        } else {
          this.notifications.error(errorMessage(error));
        }
      },
    });
  }
}
