import { httpResource } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { filter, switchMap } from 'rxjs';
import { ClientResponse, ClientsService } from '../../../core/api';
import { NotificationService } from '../../../core/notifications/notification.service';
import { openConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { ClientDialog, ClientDialogData } from '../client-dialog/client-dialog';

/**
 * Client list loaded with `httpResource`: the request is described by a URL (or a function that
 * returns one, re-evaluated when the signals it reads change) and the result is exposed as signals
 * (`value`, `isLoading`, `error`). No subscribe, no manual unsubscribe.
 *
 * Trade-off: httpResource takes a URL, so it bypasses the generated client (only its types are
 * reused). The catalog page shows the alternative: `rxResource` over a generated service method.
 *
 * The list is small, so the text filter runs in the browser with `computed`; the employee list
 * (phase 3) filters on the server with RxJS and pagination instead.
 */
@Component({
  selector: 'gep-client-list',
  imports: [
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressBarModule,
  ],
  templateUrl: './client-list.html',
  styleUrl: './client-list.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClientList {
  private readonly api = inject(ClientsService);
  private readonly dialog = inject(MatDialog);
  private readonly notifications = inject(NotificationService);

  protected readonly clients = httpResource<ClientResponse[]>(() => '/api/clients', {
    defaultValue: [],
  });

  protected readonly search = signal('');

  /** Recomputed only when the clients or the search text change. */
  protected readonly filtered = computed(() => {
    const text = normalize(this.search());
    const clients = this.clients.hasValue() ? this.clients.value() : [];
    return text
      ? clients.filter((client) =>
          [client.name, client.taxId, client.sectorName].some((value) =>
            normalize(value).includes(text),
          ),
        )
      : clients;
  });

  protected readonly columns = ['name', 'taxId', 'sector', 'actions'];

  protected openDialog(client?: ClientResponse): void {
    this.dialog
      .open<ClientDialog, ClientDialogData, ClientResponse>(ClientDialog, {
        data: { client },
        width: '560px',
      })
      .afterClosed()
      .pipe(filter(Boolean))
      .subscribe((saved) => {
        this.notifications.success($localize`:@@catalog.saved:"${saved.name}:NAME:" saved.`);
        this.clients.reload();
      });
  }

  protected remove(client: ClientResponse): void {
    openConfirmDialog(this.dialog, {
      title: $localize`:@@clients.deleteTitle:Delete client?`,
      message: $localize`:@@clients.deleteMessage:"${client.name}:NAME:" will be deleted. Clients with projects cannot be deleted.`,
      confirmLabel: $localize`:@@common.delete:Delete`,
    })
      .pipe(
        filter(Boolean),
        switchMap(() => this.api.deleteClient({ id: client.id })),
      )
      .subscribe(() => {
        this.notifications.success($localize`:@@catalog.deleted:"${client.name}:NAME:" deleted.`);
        this.clients.reload();
      });
  }
}

/** Case and accent insensitive comparison: "clinica" finds "Clínicas". */
function normalize(value: string): string {
  return value
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .toLowerCase()
    .trim();
}
