import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { TimesheetStatus } from '../../core/api';
import { TIMESHEET_STATUS_LABELS } from './timesheet-labels';

/** Status of a timesheet as a small coloured label. */
@Component({
  selector: 'gep-timesheet-status-chip',
  template: `<span class="status" [class]="'status--' + status().toLowerCase()">{{
    label()
  }}</span>`,
  styles: `
    .status {
      display: inline-block;
      padding: 2px 10px;
      border-radius: 12px;
      font: var(--mat-sys-label-medium);
      background: var(--mat-sys-surface-container-high);
      color: var(--mat-sys-on-surface);
      white-space: nowrap;
    }
    .status--submitted {
      background: var(--mat-sys-tertiary-container);
      color: var(--mat-sys-on-tertiary-container);
    }
    .status--approved,
    .status--invoiced {
      background: var(--mat-sys-primary-container);
      color: var(--mat-sys-on-primary-container);
    }
    .status--rejected {
      background: var(--mat-sys-error-container);
      color: var(--mat-sys-on-error-container);
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TimesheetStatusChip {
  readonly status = input.required<TimesheetStatus>();
  protected readonly label = computed(() => TIMESHEET_STATUS_LABELS[this.status()]);
}
