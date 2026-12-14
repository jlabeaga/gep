import { HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { CatalogApis } from '../catalog-api';
import { CatalogItemDialog, CatalogItemDialogData } from './catalog-item-dialog';

describe('CatalogItemDialog', () => {
  let fixture: ComponentFixture<CatalogItemDialog>;
  let element: HTMLElement;
  let http: HttpTestingController;
  const close = vi.fn();

  async function open(item?: CatalogItemDialogData['item']): Promise<void> {
    TestBed.configureTestingModule({
      providers: [
        provideHttpTesting(),
        {
          provide: MAT_DIALOG_DATA,
          useFactory: (): CatalogItemDialogData => ({
            api: TestBed.inject(CatalogApis).for('activities'),
            singular: 'Activity',
            item,
          }),
        },
        { provide: MatDialogRef, useValue: { close } },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(CatalogItemDialog);
    element = fixture.nativeElement;
    await fixture.whenStable();
  }

  function type(selector: string, value: string): void {
    const input = element.querySelector<HTMLInputElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  async function submit(): Promise<void> {
    element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    await fixture.whenStable();
  }

  beforeEach(() => close.mockReset());
  afterEach(() => http.verify());

  it('validates the code format before calling the API', async () => {
    await open();
    type('input[formControlName="code"]', 'with spaces');
    type('input[formControlName="name"]', 'Training');
    await submit();

    expect(element.textContent).toContain('2 to 20 letters');
  });

  it('creates the entry and closes with the saved value', async () => {
    await open();
    type('input[formControlName="code"]', 'mentoring');
    type('input[formControlName="name"]', 'Mentoring');
    await submit();

    const request = http.expectOne('/api/activities');
    expect(request.request.body).toEqual({
      code: 'mentoring',
      name: 'Mentoring',
      version: undefined,
    });
    const saved = { id: 9, code: 'MENTORING', name: 'Mentoring', version: 0 };
    request.flush(saved);

    expect(close).toHaveBeenCalledWith(saved);
  });

  it('sends the version when editing (optimistic locking)', async () => {
    await open({ id: 3, code: 'TRAINING', name: 'Training', version: 7 });
    type('input[formControlName="name"]', 'Training courses');
    await submit();

    const request = http.expectOne('/api/activities/3');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({
      code: 'TRAINING',
      name: 'Training courses',
      version: 7,
    });
  });

  it('shows a duplicated code next to the field', async () => {
    await open();
    type('input[formControlName="code"]', 'TRAINING');
    type('input[formControlName="name"]', 'Another training');
    await submit();

    http
      .expectOne('/api/activities')
      .flush({ status: 409, code: 'CODE_DUPLICATED' }, { status: 409, statusText: 'Conflict' });
    await fixture.whenStable();

    expect(element.textContent).toContain('This code is already used');
    expect(close).not.toHaveBeenCalled();
  });
});
