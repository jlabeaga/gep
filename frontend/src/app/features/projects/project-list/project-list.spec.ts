import { HttpTestingController, TestRequest } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { PageResponseProjectResponse } from '../../../core/api';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { ProjectList } from './project-list';

const PAGE: PageResponseProjectResponse = {
  content: [
    {
      id: 1,
      code: 'BANK-CORE',
      name: 'Core banking modernization',
      clientId: 1,
      clientName: 'Banco Atlántico S.A.',
      startDate: '2025-01-07',
      endDate: null,
      rates: [],
      version: 0,
    },
  ],
  page: 0,
  size: 100,
  totalElements: 1,
  totalPages: 1,
};

describe('ProjectList', () => {
  let fixture: ComponentFixture<ProjectList>;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(async () => {
    vi.useFakeTimers({ now: new Date(2026, 2, 15) });
    TestBed.configureTestingModule({ providers: [provideHttpTesting(), provideRouter([])] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ProjectList);
    element = fixture.nativeElement;
    TestBed.tick();
    http.expectOne('/api/clients').flush([]);
    projectsRequest().flush(PAGE);
    await vi.advanceTimersByTimeAsync(0);
  });

  afterEach(() => {
    http.verify();
    vi.useRealTimers();
  });

  const projectsRequest = (): TestRequest =>
    http.expectOne((request) => request.url === '/api/projects');

  it('shows open projects by default', () => {
    expect(element.querySelectorAll('tr[mat-row]')).toHaveLength(1);
    expect(element.textContent).toContain('Open-ended');
  });

  it('refetches with the search text only after the user stops typing', async () => {
    const input = element.querySelector<HTMLInputElement>('.filters__search input')!;
    for (const text of ['b', 'ba', 'ban']) {
      input.value = text;
      input.dispatchEvent(new Event('input'));
      await vi.advanceTimersByTimeAsync(100);
    }
    http.expectNone((request) => request.url === '/api/projects');

    await vi.advanceTimersByTimeAsync(300);

    const request = projectsRequest();
    expect(request.request.params.get('search')).toBe('ban');
    expect(request.request.params.get('openOn')).toBe('2026-03-15');
    request.flush(PAGE);
  });

  it('drops the date filter when "only open today" is switched off', async () => {
    element.querySelector<HTMLButtonElement>('mat-slide-toggle button')!.click();
    TestBed.tick();

    const request = projectsRequest();
    expect(request.request.params.has('openOn')).toBe(false);
    request.flush(PAGE);
  });
});
