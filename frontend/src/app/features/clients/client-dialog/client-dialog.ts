import { HttpContext, HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ClientResponse, ClientsService, SectorsService } from '../../../core/api';
import { SKIP_ERROR_NOTIFICATION } from '../../../core/http/http-context';
import { errorMessage, problemOf } from '../../../core/notifications/error-messages';
import { NotificationService } from '../../../core/notifications/notification.service';
import { cifValidator, normalizeTaxId } from '../../../shared/validators/tax-id.validators';

export interface ClientDialogData {
  /** Client to edit; none to create a new one. */
  client?: ClientResponse;
}

@Component({
  selector: 'gep-client-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  templateUrl: './client-dialog.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClientDialog {
  protected readonly data = inject<ClientDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject<MatDialogRef<ClientDialog, ClientResponse>>(MatDialogRef);
  private readonly api = inject(ClientsService);
  private readonly sectorsApi = inject(SectorsService);
  private readonly notifications = inject(NotificationService);

  /** Options of the sector select. Without `params` the resource loads once. */
  protected readonly sectors = rxResource({
    stream: () => this.sectorsApi.listSectors(),
    defaultValue: [],
  });

  protected readonly form = inject(NonNullableFormBuilder).group({
    name: [this.data.client?.name ?? '', [Validators.required, Validators.maxLength(150)]],
    taxId: [this.data.client?.taxId ?? '', [Validators.required, cifValidator]],
    // `null as number | null` types the control as nullable even in a NonNullable form group
    sectorId: [this.data.client?.sectorId ?? (null as number | null), Validators.required],
  });

  protected readonly saving = signal(false);

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const { name, taxId, sectorId } = this.form.getRawValue();
    const clientRequest = {
      name,
      taxId: normalizeTaxId(taxId),
      sectorId: sectorId!,
      version: this.data.client?.version,
    };
    const options = { context: new HttpContext().set(SKIP_ERROR_NOTIFICATION, true) };
    const client = this.data.client;
    const save$ = client
      ? this.api.updateClient({ id: client.id, clientRequest }, 'body', false, options)
      : this.api.createClient({ clientRequest }, 'body', false, options);

    save$.subscribe({
      next: (saved) => this.dialogRef.close(saved),
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        if (problemOf(error)?.code === 'CLIENT_TAX_ID_DUPLICATED') {
          this.form.controls.taxId.setErrors({ duplicated: true });
        } else {
          this.notifications.error(errorMessage(error));
        }
      },
    });
  }
}
