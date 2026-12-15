import { HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { JobRole, ProjectResponse } from '../../../core/api';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { ProjectForm } from './project-form';

const PROJECT: ProjectResponse = {
  id: 4,
  code: 'ERP',
  name: 'ERP rollout',
  clientId: 2,
  clientName: 'Acme',
  startDate: '2026-01-01',
  endDate: null,
  rates: [
    { jobRole: JobRole.PM, hourlyRate: 80 },
    { jobRole: JobRole.DEV_SENIOR, hourlyRate: 55 },
  ],
  version: 2,
};

describe('ProjectForm', () => {
  let fixture: ComponentFixture<ProjectForm>;
  let component: ProjectForm;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpTesting(), provideRouter([])] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ProjectForm);
    component = fixture.componentInstance;
    element = fixture.nativeElement;
  });

  afterEach(() => http.verify());

  const form = () => component['form'];
  const rows = () => element.querySelectorAll('[data-testid="rate-row"]');

  async function start(id?: number): Promise<void> {
    if (id) {
      fixture.componentRef.setInput('id', id);
    }
    TestBed.tick();
    http.expectOne('/api/clients').flush([]);
    if (id) {
      http.expectOne(`/api/projects/${id}`).flush(PROJECT);
    }
    await fixture.whenStable();
  }

  function clickButton(text: string): void {
    Array.from(element.querySelectorAll<HTMLButtonElement>('button'))
      .find((button) => button.textContent?.includes(text))!
      .click();
    TestBed.tick();
  }

  it('loads the project with one form row per rate', async () => {
    await start(4);

    expect(rows()).toHaveLength(2);
    expect(form().controls.rates.getRawValue()).toEqual([
      { jobRole: 'PM', hourlyRate: 80 },
      { jobRole: 'DEV_SENIOR', hourlyRate: 55 },
    ]);
    expect(element.textContent).toContain('Average: 67.50 €/h');
    expect(component.hasUnsavedChanges()).toBe(false);
  });

  it('adds and removes rate rows at runtime', async () => {
    await start(4);

    clickButton('Add rate');
    expect(rows()).toHaveLength(3);
    expect(component.hasUnsavedChanges()).toBe(true);

    rows()[0].querySelector<HTMLButtonElement>('button')!.click();
    TestBed.tick();
    expect(rows()).toHaveLength(2);
  });

  it('adds a row for each job role without rate', async () => {
    await start(4);

    clickButton('Add the 6 missing roles');

    expect(rows()).toHaveLength(8);
    expect(element.textContent).not.toContain('missing roles');
  });

  it('rejects the same job role twice', async () => {
    await start(4);
    clickButton('Add rate');
    form().controls.rates.at(2).setValue({ jobRole: JobRole.PM, hourlyRate: 90 });
    TestBed.tick();

    expect(form().controls.rates.hasError('duplicatedJobRoles')).toBe(true);
    expect(element.textContent).toContain('Each job role can only have one rate');
  });

  it('sends the edited project with its rates and version', async () => {
    await start(4);
    vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    form().controls.endDate.setValue(new Date(2026, 11, 31));
    form().controls.rates.at(1).controls.hourlyRate.setValue(57.5);

    element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();

    const request = http.expectOne('/api/projects/4');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({
      code: 'ERP',
      name: 'ERP rollout',
      clientId: 2,
      startDate: '2026-01-01',
      endDate: '2026-12-31',
      rates: [
        { jobRole: 'PM', hourlyRate: 80 },
        { jobRole: 'DEV_SENIOR', hourlyRate: 57.5 },
      ],
      version: 2,
    });
    request.flush(PROJECT);
  });
});
