import { HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { FormControl } from '@angular/forms';
import { EmployeesService } from '../../core/api';
import { provideHttpTesting } from '../../../testing/http-testing';
import { EMAIL_CHECK_DEBOUNCE_MS, emailAvailableValidator } from './email-available.validator';

describe('emailAvailableValidator', () => {
  let http: HttpTestingController;
  let control: FormControl<string>;

  beforeEach(() => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({ providers: [provideHttpTesting()] });
    http = TestBed.inject(HttpTestingController);
    control = new FormControl('', {
      nonNullable: true,
      asyncValidators: emailAvailableValidator(TestBed.inject(EmployeesService), () => 7),
    });
  });

  afterEach(() => {
    http.verify();
    vi.useRealTimers();
  });

  it('only checks the last value once the user stops typing', () => {
    control.setValue('ana@');
    vi.advanceTimersByTime(100);
    control.setValue('ana@gep');
    vi.advanceTimersByTime(100);
    control.setValue('ana@gep.example');
    expect(control.pending).toBe(true);

    vi.advanceTimersByTime(EMAIL_CHECK_DEBOUNCE_MS);

    const request = http.expectOne((req) => req.url === '/api/employees/email-availability');
    // The generated client encodes the values itself; check the URL that is actually sent
    expect(request.request.urlWithParams).toContain('email=ana%40gep.example');
    expect(request.request.urlWithParams).toContain('excludeId=7');
    request.flush({ available: false });

    expect(control.errors).toEqual({ emailTaken: true });
  });

  it('does not block the form when the check fails', () => {
    control.setValue('ana@gep.example');
    vi.advanceTimersByTime(EMAIL_CHECK_DEBOUNCE_MS);

    http
      .expectOne((req) => req.url === '/api/employees/email-availability')
      .flush(null, { status: 500, statusText: 'Error' });

    expect(control.valid).toBe(true);
  });
});
