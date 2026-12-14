import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { HoursGrouping, HoursRowResponse, ReportsService } from '../../core/api';
import { BarChart, ChartSeries } from '../../shared/chart/bar-chart';
import { CsvColumn, downloadCsv, toCsv } from '../../shared/csv';

const GROUPING_LABELS: Record<HoursGrouping, string> = {
  PROJECT: $localize`:@@reports.byProject:Project`,
  CLIENT: $localize`:@@reports.byClient:Client`,
  DEPARTMENT: $localize`:@@reports.byDepartment:Department`,
};

/** Approved hours of the period per project, client or department: chart, table and CSV. */
@Component({
  selector: 'gep-hours-report',
  imports: [
    DecimalPipe,
    MatButtonModule,
    MatButtonToggleModule,
    MatIconModule,
    MatProgressBarModule,
    BarChart,
  ],
  templateUrl: './hours-report.html',
  styleUrl: './reports.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HoursReport {
  private readonly api = inject(ReportsService);

  readonly from = input.required<string>();
  readonly to = input.required<string>();

  protected readonly groupings = Object.keys(GROUPING_LABELS) as HoursGrouping[];
  protected readonly groupingLabels = GROUPING_LABELS;
  protected readonly groupBy = signal<HoursGrouping>(HoursGrouping.PROJECT);
  /** Departments split the hours by kind; projects and clients only have project hours. */
  protected readonly byKind = computed(() => this.groupBy() === HoursGrouping.DEPARTMENT);

  protected readonly report = rxResource({
    params: () => ({ groupBy: this.groupBy(), from: this.from(), to: this.to() }),
    stream: ({ params }) => this.api.hoursReport(params),
    defaultValue: [],
  });

  protected readonly total = computed(() =>
    this.report.value().reduce((sum, row) => sum + row.totalHours, 0),
  );

  protected readonly chart = computed(() => {
    const rows = this.report.value();
    const series: ChartSeries[] = this.byKind()
      ? [
          {
            label: $localize`:@@hours.project:Projects`,
            data: rows.map((row) => row.projectHours),
          },
          {
            label: $localize`:@@hours.activity:Activities`,
            data: rows.map((row) => row.activityHours),
          },
          {
            label: $localize`:@@hours.vacation:Vacation`,
            data: rows.map((row) => row.vacationHours),
          },
        ]
      : [{ label: $localize`:@@reports.hours:Hours`, data: rows.map((row) => row.totalHours) }];
    return {
      labels: rows.map((row) =>
        this.byKind() || this.groupBy() === 'CLIENT' ? row.name : row.code,
      ),
      series,
      height: Math.max(160, rows.length * 32 + 60),
    };
  });

  protected exportCsv(): void {
    const columns: CsvColumn<HoursRowResponse>[] = [
      { header: 'code', value: (row) => row.code },
      { header: 'name', value: (row) => row.name },
      { header: 'project_hours', value: (row) => row.projectHours },
      { header: 'activity_hours', value: (row) => row.activityHours },
      { header: 'vacation_hours', value: (row) => row.vacationHours },
      { header: 'total_hours', value: (row) => row.totalHours },
    ];
    const name = `hours-by-${this.groupBy().toLowerCase()}-${this.from()}-${this.to()}.csv`;
    downloadCsv(name, toCsv(this.report.value(), columns));
  }
}
