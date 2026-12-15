import { CurrencyPipe, DecimalPipe, PercentPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { ProfitabilityRowResponse, ReportsService } from '../../core/api';
import { BarChart } from '../../shared/chart/bar-chart';
import { CsvColumn, downloadCsv, toCsv } from '../../shared/csv';

/** Billable amount, cost, profit and margin per project in the period. */
@Component({
  selector: 'gep-profitability-report',
  imports: [
    CurrencyPipe,
    DecimalPipe,
    PercentPipe,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    BarChart,
  ],
  templateUrl: './profitability-report.html',
  styleUrl: './reports.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProfitabilityReport {
  private readonly api = inject(ReportsService);

  readonly from = input.required<string>();
  readonly to = input.required<string>();

  protected readonly report = rxResource({
    params: () => ({ from: this.from(), to: this.to() }),
    stream: ({ params }) => this.api.profitabilityReport(params),
    defaultValue: [],
  });

  protected readonly totals = computed(() => {
    const rows = this.report.value();
    const sum = (value: (row: ProfitabilityRowResponse) => number) =>
      rows.reduce((total, row) => total + value(row), 0);
    const billable = sum((row) => row.billable);
    const profit = sum((row) => row.profit);
    return {
      hours: sum((row) => row.hours),
      billable,
      invoiced: sum((row) => row.invoiced),
      cost: sum((row) => row.cost),
      profit,
      margin: billable ? profit / billable : null,
    };
  });

  protected readonly chart = computed(() => {
    const rows = this.report.value();
    return {
      labels: rows.map((row) => row.code),
      // Two measures with the same unit (€) on one axis: billable next to cost per project
      series: [
        {
          label: $localize`:@@timesheets.billable:Billable`,
          data: rows.map((row) => row.billable),
        },
        { label: $localize`:@@timesheets.cost:Cost`, data: rows.map((row) => row.cost) },
      ],
      height: Math.max(180, rows.length * 44 + 60),
    };
  });

  protected exportCsv(): void {
    const columns: CsvColumn<ProfitabilityRowResponse>[] = [
      { header: 'code', value: (row) => row.code },
      { header: 'project', value: (row) => row.name },
      { header: 'client', value: (row) => row.clientName },
      { header: 'hours', value: (row) => row.hours },
      { header: 'billable', value: (row) => row.billable },
      { header: 'invoiced', value: (row) => row.invoiced },
      { header: 'cost', value: (row) => row.cost },
      { header: 'profit', value: (row) => row.profit },
      { header: 'margin', value: (row) => row.margin },
    ];
    downloadCsv(
      `profitability-${this.from()}-${this.to()}.csv`,
      toCsv(this.report.value(), columns),
    );
  }
}
