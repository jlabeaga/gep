import { HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import {
  AssignmentResponse,
  EntryType,
  JobRole,
  TimesheetResponse,
  TimesheetStatus,
} from '../../../core/api';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { provideNoAnimations } from '../../../../testing/material-testing';
import { DashboardStore } from '../../../core/dashboard/dashboard.store';
import { MyTimesheet } from './my-timesheet';

const WEEK: TimesheetResponse = {
  id: 9,
  employeeId: 1,
  employeeName: 'Marta López',
  weekStart: '2026-03-02',
  weekEnd: '2026-03-08',
  status: TimesheetStatus.DRAFT,
  rejectionReason: null,
  lines: [
    {
      type: EntryType.PROJECT,
      projectId: 4,
      projectCode: 'BANK-CORE',
      projectName: 'Core banking',
      activityId: null,
      activityName: null,
      entries: [
        { date: '2026-03-02', hours: 8 },
        { date: '2026-03-03', hours: 6 },
      ],
      totalHours: 14,
      hourlyRate: null,
      hourlyCost: null,
    },
  ],
  totalHours: 14,
  editable: true,
  version: 3,
};

const ASSIGNMENTS: AssignmentResponse[] = [
  {
    id: 1,
    projectId: 4,
    projectCode: 'BANK-CORE',
    projectName: 'Core banking',
    employeeId: 1,
    employeeName: 'Marta López',
    employeeJobRole: JobRole.DEV_SENIOR,
    startDate: '2025-01-07',
    endDate: null,
  },
  {
    id: 2,
    projectId: 5,
    projectCode: 'HEALTH-EHR',
    projectName: 'Health records',
    employeeId: 1,
    employeeName: 'Marta López',
    employeeJobRole: JobRole.DEV_SENIOR,
    startDate: '2025-03-03',
    endDate: null,
  },
];

describe('MyTimesheet', () => {
  const dashboard = { refresh: vi.fn() };
  let fixture: ComponentFixture<MyTimesheet>;
  let element: HTMLElement;
  let http: HttpTestingController;

  async function start(week: TimesheetResponse = WEEK): Promise<void> {
    TestBed.configureTestingModule({
      providers: [
        provideHttpTesting(),
        provideRouter([]),
        provideNoAnimations(),
        { provide: DashboardStore, useValue: dashboard },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(MyTimesheet);
    element = fixture.nativeElement;
    fixture.componentRef.setInput('week', '2026-03-04'); // a Wednesday: its week starts on Monday 2
    TestBed.tick();
    http.expectOne('/api/timesheets/mine/2026-03-02').flush(week);
    http.expectOne((request) => request.url === '/api/timesheets/mine').flush({ content: [] });
    http.expectOne('/api/employees/me/assignments').flush(ASSIGNMENTS);
    http
      .expectOne('/api/activities')
      .flush([{ id: 7, code: 'TRAINING', name: 'Training', version: 0 }]);
    await fixture.whenStable();
  }

  afterEach(() => http.verify());

  const text = (selector: string) => element.querySelector(selector)?.textContent?.trim();
  const cells = (row: number) => {
    const lines = element.querySelectorAll('[data-testid="timesheet-line"]');
    return lines[row].querySelectorAll<HTMLInputElement>('input');
  };

  function type(input: HTMLInputElement, value: string): void {
    input.value = value;
    input.dispatchEvent(new Event('input'));
    TestBed.tick();
  }

  function click(label: string): void {
    Array.from(element.querySelectorAll<HTMLButtonElement>('button'))
      .find((button) => button.textContent?.includes(label))!
      .click();
    TestBed.tick();
  }

  it('shows the stored hours in a grid of seven days with totals', async () => {
    await start();

    expect(text('[data-testid="week-title"]')).toBe('Mar 2, 2026 – Mar 8, 2026');
    expect(Array.from(cells(0)).map((cell) => cell.value)).toEqual(['8', '6', '', '', '', '', '']);
    expect(text('[data-testid="week-total"]')).toBe('14');
  });

  it('recalculates the totals while typing and flags days over 12 hours', async () => {
    await start();

    type(cells(0)[2], '7.5');
    expect(text('[data-testid="week-total"]')).toBe('21.5');

    type(cells(0)[2], '7.25');
    expect(element.textContent).toContain('Hours go from 0 to 12 in steps of half an hour.');

    type(cells(0)[2], '12');
    type(cells(0)[0], '12.5');
    expect(element.textContent).toContain('more than 12 hours');
  });

  it('adds a line for another assigned project from the menu', async () => {
    await start();

    click('Add line');
    const option = Array.from(document.querySelectorAll<HTMLButtonElement>('[mat-menu-item]')).find(
      (item) => item.textContent?.includes('HEALTH-EHR'),
    )!;
    // BANK-CORE is already in the grid: only the other project is offered
    expect(document.body.textContent).not.toContain('BANK-CORE · Core banking');
    option.click();
    TestBed.tick();

    expect(element.querySelectorAll('[data-testid="timesheet-line"]')).toHaveLength(2);
    expect(fixture.componentInstance.hasUnsavedChanges()).toBe(true);
  });

  it('saves only the days with hours, then submits with the new version', async () => {
    await start();
    type(cells(0)[1], '');
    type(cells(0)[4], '4');

    click('Submit');

    const save = http.expectOne('/api/timesheets/mine/2026-03-02');
    expect(save.request.method).toBe('PUT');
    expect(save.request.body).toEqual({
      lines: [
        {
          type: 'PROJECT',
          projectId: 4,
          activityId: undefined,
          entries: [
            { date: '2026-03-02', hours: 8 },
            { date: '2026-03-06', hours: 4 },
          ],
        },
      ],
      version: 3,
    });
    save.flush({ ...WEEK, version: 4 });

    const submit = http.expectOne('/api/timesheets/mine/2026-03-02/submit');
    expect(submit.request.body).toEqual({ version: 4 });
    submit.flush({ ...WEEK, status: TimesheetStatus.SUBMITTED, editable: false, version: 5 });
    TestBed.tick();
    // The list of recent weeks is reloaded
    http
      .match((request) => request.url === '/api/timesheets/mine')
      .forEach((request) => request.flush({ content: [] }));
    await fixture.whenStable();

    expect(cells(0)[0].disabled).toBe(true);
    expect(dashboard.refresh).toHaveBeenCalled(); // the menu badges and the home counters update
    expect(element.textContent).not.toContain('Save');
  });

  it('shows why a week was rejected and lets the employee fix it', async () => {
    await start({
      ...WEEK,
      status: TimesheetStatus.REJECTED,
      rejectionReason: 'Tuesday was a holiday',
    });

    expect(element.textContent).toContain('Tuesday was a holiday');
    expect(cells(0)[1].disabled).toBe(false);
  });
});
