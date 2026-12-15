import { HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { provideNoAnimations } from '../../../../testing/material-testing';
import { CatalogPage } from './catalog-page';

const DEPARTMENTS = [
  { id: 1, code: 'CONS', name: 'Business Consulting', version: 0 },
  { id: 2, code: 'DEV', name: 'Software Development', version: 3 },
];

describe('CatalogPage', () => {
  let fixture: ComponentFixture<CatalogPage>;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpTesting(), provideNoAnimations()] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(CatalogPage);
    element = fixture.nativeElement;
    // Inputs bound from the route in the app are set by hand in unit tests
    fixture.componentRef.setInput('kind', 'departments');
    // tick() runs change detection and effects, which starts the resource request. Not
    // whenStable(): it waits for pending requests, so it would wait for ever before the flush
    TestBed.tick();
  });

  afterEach(() => http.verify());

  async function flushList(url: string, body: object[]): Promise<void> {
    http.expectOne(url).flush(body);
    await fixture.whenStable();
  }

  it('loads and shows the entries of the catalog in the route', async () => {
    await flushList('/api/departments', DEPARTMENTS);

    expect(element.querySelector('h1')?.textContent).toContain('Departments');
    const rows = element.querySelectorAll('tr[mat-row]');
    expect(rows).toHaveLength(2);
    expect(rows[1].textContent).toContain('Software Development');
  });

  it('reloads when the route parameter changes (same component instance)', async () => {
    await flushList('/api/departments', DEPARTMENTS);

    fixture.componentRef.setInput('kind', 'sectors');
    TestBed.tick();
    await flushList('/api/sectors', [{ id: 5, code: 'HEALTH', name: 'Healthcare', version: 0 }]);

    expect(element.querySelector('h1')?.textContent).toContain('Sectors');
    expect(element.textContent).toContain('Healthcare');
  });

  it('shows an error with a retry button when loading fails', async () => {
    http.expectOne('/api/departments').flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();
    expect(element.querySelector('[role="alert"]')?.textContent).toContain('could not be loaded');

    element.querySelector<HTMLButtonElement>('[role="alert"] button')!.click();
    TestBed.tick();
    await flushList('/api/departments', DEPARTMENTS);

    expect(element.querySelectorAll('tr[mat-row]')).toHaveLength(2);
  });

  it('deletes an entry after confirmation and reloads the list', async () => {
    await flushList('/api/departments', DEPARTMENTS);

    element.querySelectorAll<HTMLButtonElement>('button[aria-label="Delete"]')[1].click();
    await fixture.whenStable();
    // Dialogs are rendered in the CDK overlay container, outside the component
    document.querySelector<HTMLButtonElement>('[data-testid="confirm"]')!.click();
    // afterClosed() emits once the dialog has finished closing (asynchronously)
    await fixture.whenStable();

    const request = http.expectOne('/api/departments/2');
    expect(request.request.method).toBe('DELETE');
    request.flush(null);
    TestBed.tick();
    await flushList('/api/departments', [DEPARTMENTS[0]]);

    expect(element.querySelectorAll('tr[mat-row]')).toHaveLength(1);
  });
});
