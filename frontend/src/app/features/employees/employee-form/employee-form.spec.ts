import { HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { EmployeeResponse, JobRole } from '../../../core/api';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { EMAIL_CHECK_DEBOUNCE_MS } from '../email-available.validator';
import { EmployeeForm, parseIsoDate, toIsoDate } from './employee-form';

const MARTA: EmployeeResponse = {
  id: 3,
  firstName: 'Marta',
  lastName: 'López',
  fullName: 'Marta López',
  nationalId: '05826758F',
  email: 'marta.lopez@gep.example',
  jobRole: JobRole.DEV_SENIOR,
  departmentId: 1,
  departmentName: 'Software Development',
  hourlyCost: 38,
  hireDate: '2019-01-14',
  active: true,
  version: 4,
};

describe('EmployeeForm', () => {
  let fixture: ComponentFixture<EmployeeForm>;
  let component: EmployeeForm;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(() => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({ providers: [provideHttpTesting(), provideRouter([])] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(EmployeeForm);
    component = fixture.componentInstance;
    element = fixture.nativeElement;
  });

  afterEach(() => {
    http.verify();
    vi.useRealTimers();
  });

  /** The form is protected; tests reach it by name to fill selects and the datepicker quickly. */
  const form = () => component['form'];

  function start(id?: number): void {
    if (id) {
      fixture.componentRef.setInput('id', id);
    }
    TestBed.tick();
    http
      .expectOne('/api/departments')
      .flush([{ id: 1, code: 'DEV', name: 'Development', version: 0 }]);
  }

  function answerEmailCheck(available: boolean): string {
    vi.advanceTimersByTime(EMAIL_CHECK_DEBOUNCE_MS);
    const request = http.expectOne((req) => req.url === '/api/employees/email-availability');
    request.flush({ available });
    TestBed.tick();
    return request.request.urlWithParams;
  }

  function fillValidEmployee(): void {
    form().setValue({
      firstName: ' Ana ',
      lastName: 'Pérez',
      nationalId: 'x1234567-l',
      email: 'ana.perez@gep.example',
      jobRole: JobRole.QA_SENIOR,
      departmentId: 1,
      hourlyCost: 33.5,
      hireDate: new Date(2026, 0, 12),
    });
    form().markAsDirty();
  }

  function submit(): void {
    element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    TestBed.tick();
  }

  it('hires an employee sending normalized values and a yyyy-MM-dd date', () => {
    start();
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fillValidEmployee();
    // A new employee has no id to exclude from the check
    expect(answerEmailCheck(true)).not.toContain('excludeId');

    submit();

    const request = http.expectOne('/api/employees');
    expect(request.request.body).toEqual({
      firstName: 'Ana',
      lastName: 'Pérez',
      nationalId: 'X1234567L',
      email: 'ana.perez@gep.example',
      jobRole: 'QA_SENIOR',
      departmentId: 1,
      hourlyCost: 33.5,
      hireDate: '2026-01-12',
      version: undefined,
    });
    request.flush({ ...MARTA, fullName: 'Ana Pérez' });

    expect(navigate).toHaveBeenCalledWith(['/employees']);
    expect(component.hasUnsavedChanges()).toBe(false);
  });

  it('waits for a running email check before submitting', () => {
    start();
    fillValidEmployee();
    submit();
    http.expectNone('/api/employees');

    answerEmailCheck(true);

    expect(http.expectOne('/api/employees').request.method).toBe('POST');
  });

  it('shows the asynchronous email error and does not submit', () => {
    start();
    fillValidEmployee();
    expect(form().controls.email.pending).toBe(true);

    answerEmailCheck(false);
    submit();

    http.expectNone('/api/employees');
    expect(element.textContent).toContain('Another employee has this email');
  });

  it('shows a duplicated national id reported by the server next to the field', () => {
    start();
    fillValidEmployee();
    answerEmailCheck(true);
    submit();

    http
      .expectOne('/api/employees')
      .flush(
        { status: 409, code: 'EMPLOYEE_NATIONAL_ID_DUPLICATED' },
        { status: 409, statusText: 'Conflict' },
      );
    TestBed.tick();

    expect(element.textContent).toContain('Another employee has this national id');
    expect(component.hasUnsavedChanges()).toBe(true);
  });

  it('loads the employee to edit and tracks unsaved changes', async () => {
    start(3);
    http.expectOne('/api/employees/3').flush(MARTA);
    // The resource publishes its value in a microtask; then the effect fills the form.
    // (whenStable() would wait for ever here: fake timers never let the app become stable)
    await vi.advanceTimersByTimeAsync(0);
    TestBed.tick();
    // Filling the form runs the async email validator, excluding the employee itself
    expect(answerEmailCheck(true)).toContain('excludeId=3');

    expect(form().getRawValue()).toMatchObject({
      firstName: 'Marta',
      email: 'marta.lopez@gep.example',
    });
    expect(form().controls.hireDate.value).toEqual(new Date(2019, 0, 14));
    expect(component.hasUnsavedChanges()).toBe(false);

    const input = element.querySelector<HTMLInputElement>('input[formControlName="firstName"]')!;
    input.value = 'Marta Isabel';
    input.dispatchEvent(new Event('input'));

    expect(component.hasUnsavedChanges()).toBe(true);
  });

  it('converts dates without time zone shifts', () => {
    expect(toIsoDate(new Date(2026, 11, 31, 23, 30))).toBe('2026-12-31');
    expect(parseIsoDate('2026-01-01')).toEqual(new Date(2026, 0, 1));
  });
});
