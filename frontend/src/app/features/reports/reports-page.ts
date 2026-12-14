import { ChangeDetectionStrategy, Component, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { provideNativeDateAdapter } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatTabsModule } from '@angular/material/tabs';
import { toIsoDate } from '../../shared/dates';
import { HoursReport } from './hours-report';
import { ProfitabilityReport } from './profitability-report';

/** Default period: from the first day of the month two months ago until today. */
function defaultPeriod(): { start: Date; end: Date } {
  const today = new Date();
  return { start: new Date(today.getFullYear(), today.getMonth() - 2, 1), end: today };
}

/**
 * Reports for managers. The page owns the period; each tab is a child component that receives it
 * as inputs and loads its own data.
 */
@Component({
  selector: 'gep-reports-page',
  imports: [
    FormsModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatTabsModule,
    HoursReport,
    ProfitabilityReport,
  ],
  providers: [provideNativeDateAdapter()],
  template: `
    <header class="page-header">
      <h1 i18n="@@reports.title">Reports</h1>
    </header>

    <mat-form-field class="period">
      <mat-label i18n="@@reports.period">Period</mat-label>
      <mat-date-range-input [rangePicker]="picker">
        <input
          matStartDate
          [ngModel]="start()"
          (ngModelChange)="start.set($event)"
          i18n-placeholder="@@projects.startDate"
          placeholder="Start"
        />
        <input
          matEndDate
          [ngModel]="end()"
          (ngModelChange)="end.set($event)"
          i18n-placeholder="@@projects.endDate"
          placeholder="End"
        />
      </mat-date-range-input>
      <mat-datepicker-toggle matIconSuffix [for]="picker" />
      <mat-date-range-picker #picker />
      <mat-hint i18n="@@reports.periodHint"
        >Approved and invoiced hours only. At most a year.</mat-hint
      >
    </mat-form-field>

    @if (period(); as period) {
      <mat-tab-group mat-stretch-tabs="false" animationDuration="0ms">
        <mat-tab i18n-label="@@reports.hours" label="Hours">
          <gep-hours-report [from]="period.from" [to]="period.to" />
        </mat-tab>
        <mat-tab i18n-label="@@reports.profitability" label="Profitability">
          <!-- Tab content is created when the tab is opened (lazy) -->
          <ng-template matTabContent>
            <gep-profitability-report [from]="period.from" [to]="period.to" />
          </ng-template>
        </mat-tab>
      </mat-tab-group>
    }
  `,
  styles: `
    .period {
      width: min(360px, 100%);
      margin-bottom: 8px;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ReportsPage {
  protected readonly start = signal<Date | null>(defaultPeriod().start);
  protected readonly end = signal<Date | null>(defaultPeriod().end);

  /** Null while the user is choosing the range (only the start set): the tabs keep the old data. */
  protected readonly period = computed(
    () => {
      const [start, end] = [this.start(), this.end()];
      return start && end ? { from: toIsoDate(start), to: toIsoDate(end) } : null;
    },
    // A new object each time would reload the reports even if the dates are the same
    { equal: (a, b) => a?.from === b?.from && a?.to === b?.to },
  );
}
