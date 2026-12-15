import { HttpRequest } from '@angular/common/http';
import { HttpTestingController, TestRequest } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import {
  EmployeeResponse,
  JobRole,
  PageResponseEmployeeResponse,
  SecurityRole,
} from '../../../core/api';
import { storeSession } from '../../../../testing/auth-testing';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { EmployeeList, SEARCH_DEBOUNCE_MS } from './employee-list';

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
  version: 0,
};

function pageOf(
  content: EmployeeResponse[],
  totalElements = content.length,
): PageResponseEmployeeResponse {
  return { content, page: 0, size: 20, totalElements, totalPages: Math.ceil(totalElements / 20) };
}

const isSearch = (request: HttpRequest<unknown>) => request.url === '/api/employees';

/**
 * Fake timers control `debounceTime`: time only moves when the test calls advanceTimersByTime,
 * so "the user types three letters quickly" is deterministic.
 */
describe('EmployeeList', () => {
  let fixture: ComponentFixture<EmployeeList>;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(() => {
    vi.useFakeTimers();
    storeSession(SecurityRole.ADMIN);
    TestBed.configureTestingModule({ providers: [provideHttpTesting(), provideRouter([])] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(EmployeeList);
    element = fixture.nativeElement;
    TestBed.tick();
    http.expectOne('/api/departments').flush([]);
  });

  afterEach(() => {
    http.verify();
    vi.useRealTimers();
    localStorage.clear();
  });

  function type(text: string): void {
    const input = element.querySelector<HTMLInputElement>('.filters__search input')!;
    input.value = text;
    input.dispatchEvent(new Event('input'));
  }

  function expectSearch(): TestRequest {
    return http.expectOne(isSearch);
  }

  it('loads the first page of active employees sorted by name', () => {
    vi.advanceTimersByTime(SEARCH_DEBOUNCE_MS);

    const request = expectSearch();
    expect(request.request.params.toString()).toBe(
      'active=true&page=0&size=20&sort=name&direction=ASC',
    );
    request.flush(pageOf([MARTA]));
    TestBed.tick();

    expect(element.querySelectorAll('tr[mat-row]')).toHaveLength(1);
    expect(element.textContent).toContain('López, Marta');
  });

  it('sends one request when the user stops typing (debounceTime)', () => {
    vi.advanceTimersByTime(SEARCH_DEBOUNCE_MS);
    expectSearch().flush(pageOf([]));

    type('m');
    vi.advanceTimersByTime(100);
    type('ma');
    vi.advanceTimersByTime(100);
    type('mar');
    http.expectNone(isSearch);

    vi.advanceTimersByTime(SEARCH_DEBOUNCE_MS);

    expect(expectSearch().request.params.get('search')).toBe('mar');
  });

  it('cancels the previous request when a new search starts (switchMap)', () => {
    vi.advanceTimersByTime(SEARCH_DEBOUNCE_MS);
    expectSearch().flush(pageOf([]));

    type('ana');
    vi.advanceTimersByTime(SEARCH_DEBOUNCE_MS);
    const slow = expectSearch();

    type('marta');
    vi.advanceTimersByTime(SEARCH_DEBOUNCE_MS);

    expect(slow.cancelled).toBe(true);
    expectSearch().flush(pageOf([MARTA]));
  });

  it('goes back to the first page when the search changes', () => {
    vi.advanceTimersByTime(SEARCH_DEBOUNCE_MS);
    expectSearch().flush(pageOf([MARTA], 45));
    TestBed.tick();

    element.querySelector<HTMLButtonElement>('.mat-mdc-paginator-navigation-next')!.click();
    expect(expectSearch().request.params.get('page')).toBe('1');

    type('lopez');
    vi.advanceTimersByTime(SEARCH_DEBOUNCE_MS);

    expect(expectSearch().request.params.get('page')).toBe('0');
  });
});
