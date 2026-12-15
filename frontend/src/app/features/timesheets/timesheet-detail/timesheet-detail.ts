import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  computed,
  inject,
  input,
  numberAttribute,
} from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { Observable, filter } from 'rxjs';
import { TimesheetLineResponse, TimesheetResponse, TimesheetsService } from '../../../core/api';
import { DashboardStore } from '../../../core/dashboard/dashboard.store';
import { NotificationService } from '../../../core/notifications/notification.service';
import { openRejectDialog } from '../reject-dialog/reject-dialog';
import { VACATION_LABEL } from '../timesheet-labels';
import { TimesheetStatusChip } from '../timesheet-status-chip';
import { weekDays } from '../week';

interface Row {
  label: string;
  detail: string | null;
  hours: (number | null)[];
  total: number;
  rate: number | null;
  cost: number | null;
}

/**
 * A timesheet as a manager sees it (/timesheets/:id): read-only grid, the snapshot of rates and
 * costs once approved, and the workflow actions allowed in its status.
 */
@Component({
  selector: 'gep-timesheet-detail',
  imports: [
    RouterLink,
    DatePipe,
    DecimalPipe,
    CurrencyPipe,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    TimesheetStatusChip,
  ],
  templateUrl: './timesheet-detail.html',
  styleUrl: './timesheet-detail.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TimesheetDetail {
  private readonly api = inject(TimesheetsService);
  private readonly dialog = inject(MatDialog);
  private readonly notifications = inject(NotificationService);
  private readonly dashboard = inject(DashboardStore);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly timesheet = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.getTimesheet({ id }),
  });

  protected readonly days = computed(() =>
    this.timesheet.hasValue() ? weekDays(this.timesheet.value().weekStart) : [],
  );

  protected readonly rows = computed<Row[]>(() =>
    this.timesheet.hasValue() ? this.timesheet.value().lines.map((line) => this.row(line)) : [],
  );

  protected readonly hasSnapshot = computed(() => this.rows().some((row) => row.rate !== null));
  protected readonly billable = computed(() =>
    this.rows().reduce((sum, row) => sum + row.total * (row.rate ?? 0), 0),
  );
  protected readonly cost = computed(() =>
    this.rows().reduce((sum, row) => sum + row.total * (row.cost ?? 0), 0),
  );

  protected readonly status = computed(() => this.timesheet.value()?.status);
  protected readonly canApprove = computed(() => this.status() === 'SUBMITTED');
  protected readonly canReject = computed(
    () => this.status() === 'SUBMITTED' || this.status() === 'APPROVED',
  );
  protected readonly canInvoice = computed(() => this.status() === 'APPROVED');

  protected approve(): void {
    this.run(
      (id, version) => this.api.approveTimesheet({ id, versionRequest: { version } }),
      $localize`:@@timesheets.approved:Timesheet approved.`,
    );
  }

  protected invoice(): void {
    this.run(
      (id, version) => this.api.invoiceTimesheet({ id, versionRequest: { version } }),
      $localize`:@@timesheets.invoiced:Timesheet marked as invoiced.`,
    );
  }

  protected reject(): void {
    openRejectDialog(this.dialog)
      .pipe(filter((reason): reason is string => !!reason))
      .subscribe((reason) =>
        this.run(
          (id, version) => this.api.rejectTimesheet({ id, rejectRequest: { reason, version } }),
          $localize`:@@timesheets.rejected:Timesheet sent back to the employee.`,
        ),
      );
  }

  /** Runs a workflow action with the current version and shows the updated timesheet. */
  private run(
    action: (id: number, version: number) => Observable<TimesheetResponse>,
    message: string,
  ): void {
    const current = this.timesheet.value()!;
    action(current.id!, current.version!).subscribe({
      next: (updated) => {
        this.timesheet.set(updated);
        this.dashboard.refresh(); // updates the counters of the menu and the home page
        this.notifications.success(message);
      },
      error: () => undefined, // shown by the error interceptor (e.g. a missing rate)
    });
  }

  private row(line: TimesheetLineResponse): Row {
    const label =
      line.type === 'PROJECT'
        ? line.projectCode
        : line.type === 'ACTIVITY'
          ? line.activityName
          : VACATION_LABEL;
    return {
      label: label ?? '',
      detail: line.type === 'PROJECT' ? line.projectName : null,
      hours: this.days().map(
        (day) => line.entries.find((entry) => entry.date === day)?.hours ?? null,
      ),
      total: line.totalHours,
      rate: line.hourlyRate,
      cost: line.hourlyCost,
    };
  }
}
