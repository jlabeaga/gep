import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { filter, switchMap } from 'rxjs';
import { CatalogItemResponse } from '../../../core/api';
import { NotificationService } from '../../../core/notifications/notification.service';
import { openConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { CatalogApis } from '../catalog-api';
import {
  CatalogItemDialog,
  CatalogItemDialogData,
} from '../catalog-item-dialog/catalog-item-dialog';
import { CATALOG_LABELS, CatalogKind } from '../catalog-kind';

/**
 * One page for the three catalogs: the `kind` route parameter (/catalogs/:kind) arrives as an
 * input thanks to `withComponentInputBinding()`.
 *
 * Data loading with `rxResource`: a signal-based wrapper over an Observable. `params` is reactive,
 * so navigating from /catalogs/sectors to /catalogs/activities (same component instance) reloads
 * the list automatically, cancelling the previous request. Compare with the clients page, which
 * uses `httpResource` with a URL.
 */
@Component({
  selector: 'gep-catalog-page',
  imports: [MatTableModule, MatButtonModule, MatIconModule, MatTooltipModule, MatProgressBarModule],
  templateUrl: './catalog-page.html',
  styleUrl: './catalog-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CatalogPage {
  private readonly apis = inject(CatalogApis);
  private readonly dialog = inject(MatDialog);
  private readonly notifications = inject(NotificationService);

  /** Route parameter; the route's canMatch guarantees it's a valid kind. */
  readonly kind = input.required<CatalogKind>();

  protected readonly labels = computed(() => CATALOG_LABELS[this.kind()]);
  private readonly api = computed(() => this.apis.for(this.kind()));

  protected readonly items = rxResource({
    params: () => this.api(),
    stream: ({ params: api }) => api.list(),
  });

  protected readonly columns = ['code', 'name', 'actions'];

  protected openDialog(item?: CatalogItemResponse): void {
    const data: CatalogItemDialogData = { api: this.api(), singular: this.labels().singular, item };
    this.dialog
      .open<CatalogItemDialog, CatalogItemDialogData, CatalogItemResponse>(CatalogItemDialog, {
        data,
        width: '480px',
      })
      .afterClosed()
      .pipe(filter(Boolean))
      .subscribe((saved) => {
        this.notifications.success($localize`:@@catalog.saved:"${saved.name}:NAME:" saved.`);
        this.items.reload();
      });
  }

  protected remove(item: CatalogItemResponse): void {
    openConfirmDialog(this.dialog, {
      title: $localize`:@@catalog.deleteTitle:Delete ${this.labels().singular}:SINGULAR:?`,
      message: $localize`:@@catalog.deleteMessage:"${item.name}:NAME:" will be deleted. Entries that are in use cannot be deleted.`,
      confirmLabel: $localize`:@@common.delete:Delete`,
    })
      .pipe(
        filter(Boolean),
        switchMap(() => this.api().remove(item.id)),
      )
      .subscribe(() => {
        this.notifications.success($localize`:@@catalog.deleted:"${item.name}:NAME:" deleted.`);
        this.items.reload();
      });
  }
}
