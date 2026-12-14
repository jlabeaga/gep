import { HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HoursRowResponse } from '../../core/api';
import { provideHttpTesting } from '../../../testing/http-testing';
import { BarChart } from '../../shared/chart/bar-chart';
import { BarChartStub } from '../../shared/chart/bar-chart.stub';
import { HoursReport } from './hours-report';

const BY_DEPARTMENT: HoursRowResponse[] = [
  {
    id: 1,
    code: 'DEV',
    name: 'Software Development',
    projectHours: 300,
    activityHours: 20,
    vacationHours: 40,
    totalHours: 360,
  },
  {
    id: 2,
    code: 'QA',
    name: 'Quality Assurance',
    projectHours: 100,
    activityHours: 4,
    vacationHours: 0,
    totalHours: 104,
  },
];

describe('HoursReport', () => {
  let fixture: ComponentFixture<HoursReport>;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(async () => {
    TestBed.configureTestingModule({ providers: [provideHttpTesting()] });
    // jsdom has no canvas: the real chart is replaced by a stub that shows its inputs
    TestBed.overrideComponent(HoursReport, {
      remove: { imports: [BarChart] },
      add: { imports: [BarChartStub] },
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(HoursReport);
    element = fixture.nativeElement;
    fixture.componentRef.setInput('from', '2026-10-01');
    fixture.componentRef.setInput('to', '2026-12-31');
    TestBed.tick();
    http.expectOne((request) => request.url === '/api/reports/hours').flush([]);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  it('loads the period grouped by project first', () => {
    expect(element.textContent).toContain('There are no approved hours in this period.');
  });

  it('reloads when the grouping changes and splits department hours by kind', async () => {
    Array.from(element.querySelectorAll<HTMLButtonElement>('mat-button-toggle button'))
      .find((button) => button.textContent?.includes('Department'))!
      .click();
    TestBed.tick();

    const request = http.expectOne((r) => r.url === '/api/reports/hours');
    expect(request.request.urlWithParams).toContain('groupBy=DEPARTMENT');
    expect(request.request.urlWithParams).toContain('from=2026-10-01');
    request.flush(BY_DEPARTMENT);
    await fixture.whenStable();

    const chart = fixture.debugElement.query(
      (node) => node.componentInstance instanceof BarChartStub,
    ).componentInstance as BarChartStub;
    expect(chart.labels()).toEqual(['Software Development', 'Quality Assurance']);
    expect(chart.series().map((series) => series.label)).toEqual([
      'Projects',
      'Activities',
      'Vacation',
    ]);
    expect(chart.stacked()).toBe(true);
    expect(element.querySelector('[data-testid="hours-total"]')?.textContent).toContain('464');
  });
});
