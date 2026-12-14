import { DecimalPipe, formatDate } from '@angular/common';
import { ChangeDetectionStrategy, Component, LOCALE_ID, computed, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { WeekHoursResponse } from '../../core/api';
import { AuthStore } from '../../core/auth/auth.store';
import { HasRoleDirective } from '../../core/auth/has-role.directive';
import { DashboardStore } from '../../core/dashboard/dashboard.store';
import { BarChart, ChartSeries } from '../../shared/chart/bar-chart';

/**
 * Dashboard: counters and charts from the DashboardStore. The page only reads signals; the store
 * loads them and refreshes them after timesheet actions anywhere in the app.
 */
@Component({
  selector: 'gep-home',
  imports: [
    RouterLink,
    DecimalPipe,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    HasRoleDirective,
    BarChart,
  ],
  templateUrl: './home.html',
  styleUrl: './home.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Home {
  protected readonly auth = inject(AuthStore);
  protected readonly dashboard = inject(DashboardStore);
  private readonly locale = inject(LOCALE_ID);

  protected readonly myChart = computed(() => this.chartData(this.dashboard.my()?.weeks ?? []));
  protected readonly teamChart = computed(() => this.chartData(this.dashboard.team()?.weeks ?? []));

  /** Hours of the latest week, the one the employee is most likely filling in. */
  protected readonly hoursThisWeek = computed(() => {
    const last = this.dashboard.my()?.weeks.at(-1);
    return last ? last.projectHours + last.activityHours + last.vacationHours : 0;
  });

  private chartData(weeks: WeekHoursResponse[]): { labels: string[]; series: ChartSeries[] } {
    return {
      labels: weeks.map((week) => formatDate(week.weekStart, 'd MMM', this.locale)),
      // Always the same order: each kind of hours keeps its colour in every chart
      series: [
        {
          label: $localize`:@@hours.project:Projects`,
          data: weeks.map((week) => week.projectHours),
        },
        {
          label: $localize`:@@hours.activity:Activities`,
          data: weeks.map((week) => week.activityHours),
        },
        {
          label: $localize`:@@hours.vacation:Vacation`,
          data: weeks.map((week) => week.vacationHours),
        },
      ],
    };
  }
}
