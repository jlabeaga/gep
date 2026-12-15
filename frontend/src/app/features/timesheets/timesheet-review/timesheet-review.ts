import { DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import { TimesheetStatus, TimesheetsService } from '../../../core/api';
import { TIMESHEET_STATUS_LABELS, TIMESHEET_STATUSES } from '../timesheet-labels';
import { TimesheetStatusChip } from '../timesheet-status-chip';

/** Managers' list of timesheets, by default the ones waiting for approval. */
@Component({
  selector: 'gep-timesheet-review',
  imports: [
    RouterLink,
    DatePipe,
    DecimalPipe,
    MatButtonToggleModule,
    MatTableModule,
    MatPaginatorModule,
    MatProgressBarModule,
    TimesheetStatusChip,
  ],
  templateUrl: './timesheet-review.html',
  styleUrl: './timesheet-review.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TimesheetReview {
  private readonly api = inject(TimesheetsService);

  protected readonly statuses = TIMESHEET_STATUSES;
  protected readonly statusLabels = TIMESHEET_STATUS_LABELS;
  protected readonly status = signal<TimesheetStatus | ''>(TimesheetStatus.SUBMITTED);
  protected readonly page = signal({ index: 0, size: 20 });

  /** params is a computed object: any change of status or page fetches again. */
  protected readonly timesheets = rxResource({
    params: () => ({ status: this.status(), ...this.page() }),
    stream: ({ params }) =>
      this.api.searchTimesheets({
        status: params.status || undefined,
        page: params.index,
        size: params.size,
      }),
  });

  protected readonly rows = computed(() =>
    this.timesheets.hasValue() ? this.timesheets.value().content : [],
  );

  protected readonly columns = ['weekStart', 'employee', 'hours', 'status'];

  protected changeStatus(status: TimesheetStatus | ''): void {
    this.status.set(status);
    this.page.update((page) => ({ ...page, index: 0 }));
  }

  protected changePage(event: PageEvent): void {
    this.page.set({ index: event.pageIndex, size: event.pageSize });
  }
}
