import { Component, input } from '@angular/core';
import { ChartSeries, ValueFormat } from './bar-chart';

/**
 * Test double of BarChart: jsdom has no canvas, so component tests swap the real chart for this
 * stub (TestBed.overrideComponent) and check the data passed to it instead of pixels.
 */
@Component({
  selector: 'gep-bar-chart',
  template: `<div data-testid="chart">{{ caption() }}: {{ labels().join(', ') }}</div>`,
})
export class BarChartStub {
  readonly caption = input.required<string>();
  readonly labels = input.required<string[]>();
  readonly series = input.required<ChartSeries[]>();
  readonly horizontal = input(false);
  readonly stacked = input(false);
  readonly valueFormat = input<ValueFormat>('hours');
  readonly height = input(320);
}
