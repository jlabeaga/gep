import { formatCurrency, formatNumber } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  ElementRef,
  LOCALE_ID,
  afterRenderEffect,
  computed,
  inject,
  input,
  signal,
  viewChild,
} from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import {
  BarController,
  BarElement,
  CategoryScale,
  Chart,
  ChartConfiguration,
  Legend,
  LinearScale,
  Tooltip,
} from 'chart.js';
import { ThemeService } from '../../core/theme/theme.service';

// Tree-shaking: register only what bar charts use (instead of importing 'chart.js/auto')
Chart.register(BarController, BarElement, CategoryScale, LinearScale, Tooltip, Legend);

export interface ChartSeries {
  label: string;
  data: number[];
}

export type ValueFormat = 'hours' | 'currency';

/**
 * Categorical colours in a fixed order (series 1, 2, 3), one set per theme. Checked for colour
 * vision deficiencies and contrast against light and dark surfaces. A series keeps its colour
 * whatever the other series are: callers always pass them in the same order.
 */
const SERIES_COLORS = {
  light: ['#257de0', '#f47230', '#00b894'],
  dark: ['#338ced', '#e76624', '#00a888'],
};

/**
 * Bar chart: a thin Angular wrapper around Chart.js (a canvas library that knows nothing about
 * Angular).
 *
 * - The configuration is a `computed` of the inputs and the theme.
 * - `afterRenderEffect` draws it once the canvas exists, and again whenever the configuration
 *   changes; `DestroyRef` frees the Chart.js instance with the component.
 * - Every chart can switch to a table: the same data for screen readers, keyboard users and anyone
 *   who prefers numbers to bars.
 */
@Component({
  selector: 'gep-bar-chart',
  imports: [MatButtonModule, MatIconModule],
  templateUrl: './bar-chart.html',
  styleUrl: './bar-chart.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BarChart {
  readonly caption = input.required<string>();
  readonly labels = input.required<string[]>();
  readonly series = input.required<ChartSeries[]>();
  /** Bars along the x axis (long category names read better on the y axis). */
  readonly horizontal = input(false);
  readonly stacked = input(false);
  readonly valueFormat = input<ValueFormat>('hours');
  readonly height = input(320);

  private readonly theme = inject(ThemeService);
  private readonly locale = inject(LOCALE_ID);
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly canvas = viewChild.required<ElementRef<HTMLCanvasElement>>('canvas');
  private chart: Chart<'bar'> | undefined;

  protected readonly showTable = signal(false);

  protected readonly rows = computed(() =>
    this.labels().map((label, index) => ({
      label,
      values: this.series().map((series) => series.data[index] ?? 0),
    })),
  );

  private readonly config = computed<ChartConfiguration<'bar'>>(() => {
    const dark = this.theme.darkMode();
    const colors = SERIES_COLORS[dark ? 'dark' : 'light'];
    const text = this.themeColor('--mat-sys-on-surface-variant', '#666666');
    const grid = this.themeColor('--mat-sys-outline-variant', '#e0e0e0');
    const surface = this.themeColor('--mat-sys-surface', '#ffffff');
    const stacked = this.stacked();
    const series = this.series();
    const valueAxis = this.horizontal() ? 'x' : 'y';
    const categoryAxis = this.horizontal() ? 'y' : 'x';

    return {
      type: 'bar',
      data: {
        labels: this.labels(),
        datasets: series.map((item, index) => ({
          label: item.label,
          data: item.data,
          backgroundColor: colors[index % colors.length],
          // Thin bars with a rounded data end; stacked segments are split by a surface-coloured gap
          maxBarThickness: 22,
          borderRadius: stacked && index < series.length - 1 ? 0 : 4,
          borderSkipped: 'start',
          borderColor: surface,
          borderWidth: stacked ? 1 : 0,
        })),
      },
      options: {
        indexAxis: this.horizontal() ? 'y' : 'x',
        maintainAspectRatio: false,
        animation: false,
        interaction: { mode: 'index', intersect: false },
        plugins: {
          // A legend only identifies something when there are several series
          legend: {
            display: series.length > 1,
            position: 'top',
            align: 'start',
            labels: { color: text, usePointStyle: true, pointStyle: 'rectRounded', boxWidth: 10 },
          },
          tooltip: {
            callbacks: {
              label: (context) =>
                `${context.dataset.label}: ${this.format(Number(context.parsed[valueAxis]))}`,
            },
          },
        },
        scales: {
          [categoryAxis]: {
            stacked,
            grid: { display: false },
            border: { color: grid },
            ticks: { color: text },
          },
          [valueAxis]: {
            stacked,
            beginAtZero: true,
            grid: { color: grid },
            border: { display: false },
            ticks: { color: text, callback: (value) => this.format(Number(value)) },
          },
        },
      },
    };
  });

  constructor() {
    afterRenderEffect(() => {
      const config = this.config();
      this.chart?.destroy();
      this.chart = new Chart(this.canvas().nativeElement, config);
    });
    inject(DestroyRef).onDestroy(() => this.chart?.destroy());
  }

  /**
   * Value of a Material colour token, resolved by the browser. The tokens are written with CSS
   * functions such as light-dark(), which canvas libraries can't parse: a probe element turns them
   * into plain rgb() values.
   */
  private themeColor(token: string, fallback: string): string {
    const probe = document.createElement('span');
    probe.style.color = `var(${token}, ${fallback})`;
    this.host.nativeElement.appendChild(probe);
    const color = getComputedStyle(probe).color;
    probe.remove();
    return color || fallback;
  }

  protected format(value: number): string {
    return this.valueFormat() === 'currency'
      ? formatCurrency(value, this.locale, '€', 'EUR', '1.0-0')
      : `${formatNumber(value, this.locale, '1.0-1')} h`;
  }
}
