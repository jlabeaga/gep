import { HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { EntryType, TimesheetResponse, TimesheetStatus } from '../../../core/api';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { provideNoAnimations } from '../../../../testing/material-testing';
import { DashboardStore } from '../../../core/dashboard/dashboard.store';
import { TimesheetDetail } from './timesheet-detail';

const SUBMITTED: TimesheetResponse = {
  id: 9,
  employeeId: 1,
  employeeName: 'Marta López',
  weekStart: '2026-03-02',
  weekEnd: '2026-03-08',
  status: TimesheetStatus.SUBMITTED,
  rejectionReason: null,
  lines: [
    {
      type: EntryType.PROJECT,
      projectId: 4,
      projectCode: 'BANK-CORE',
      projectName: 'Core banking',
      activityId: null,
      activityName: null,
      entries: [{ date: '2026-03-02', hours: 8 }],
      totalHours: 8,
      hourlyRate: null,
      hourlyCost: null,
    },
    {
      type: EntryType.VACATION,
      projectId: null,
      projectCode: null,
      projectName: null,
      activityId: null,
      activityName: null,
      entries: [{ date: '2026-03-03', hours: 8 }],
      totalHours: 8,
      hourlyRate: null,
      hourlyCost: null,
    },
  ],
  totalHours: 16,
  editable: false,
  version: 2,
};

describe('TimesheetDetail', () => {
  const dashboard = { refresh: vi.fn() };
  let fixture: ComponentFixture<TimesheetDetail>;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpTesting(),
        provideRouter([]),
        provideNoAnimations(),
        { provide: DashboardStore, useValue: dashboard },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TimesheetDetail);
    element = fixture.nativeElement;
    fixture.componentRef.setInput('id', '9');
    TestBed.tick();
    http.expectOne('/api/timesheets/9').flush(SUBMITTED);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  const buttons = () =>
    Array.from(element.querySelectorAll('button')).map((button) => button.textContent?.trim());

  it('offers the actions allowed for a submitted timesheet', () => {
    expect(element.textContent).toContain('Vacation');
    expect(buttons()).toEqual(['undoReject', 'checkApprove']);
  });

  it('approves with the current version and shows the snapshot', async () => {
    element.querySelectorAll('button')[1].click();

    const request = http.expectOne('/api/timesheets/9/approve');
    expect(request.request.body).toEqual({ version: 2 });
    const approved = structuredClone(SUBMITTED);
    approved.status = TimesheetStatus.APPROVED;
    approved.lines[0].hourlyRate = 60.5;
    approved.lines[0].hourlyCost = 38;
    request.flush(approved);
    await fixture.whenStable();

    expect(element.querySelector('[data-testid="billable"]')?.textContent).toContain('€484.00');
    expect(buttons()).toEqual(['undoReject', 'receipt_longMark as invoiced']);
    expect(dashboard.refresh).toHaveBeenCalled();
  });

  it('asks for a reason before rejecting', async () => {
    element.querySelectorAll('button')[0].click();
    TestBed.tick();
    const dialog = document.querySelector('gep-reject-dialog')!;
    const textarea = dialog.querySelector('textarea')!;
    textarea.value = 'Monday was a holiday';
    textarea.dispatchEvent(new Event('input'));
    dialog.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    await fixture.whenStable();

    const request = http.expectOne('/api/timesheets/9/reject');
    expect(request.request.body).toEqual({ reason: 'Monday was a holiday', version: 2 });
    request.flush({
      ...SUBMITTED,
      status: TimesheetStatus.REJECTED,
      rejectionReason: 'Monday was a holiday',
    });
    await fixture.whenStable();

    expect(element.textContent).toContain('Monday was a holiday');
    expect(buttons()).toEqual([]);
  });
});
