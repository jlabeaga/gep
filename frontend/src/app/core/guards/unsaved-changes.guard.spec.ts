import { TestBed } from '@angular/core/testing';
import { MatDialog } from '@angular/material/dialog';
import { ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { Observable, firstValueFrom, of } from 'rxjs';
import { HasUnsavedChanges, unsavedChangesGuard } from './unsaved-changes.guard';

describe('unsavedChangesGuard', () => {
  const open = vi.fn();

  function runGuard(component: HasUnsavedChanges) {
    return TestBed.runInInjectionContext(() =>
      unsavedChangesGuard(
        component,
        {} as ActivatedRouteSnapshot,
        {} as RouterStateSnapshot,
        {} as RouterStateSnapshot,
      ),
    );
  }

  beforeEach(() => {
    open.mockReset();
    TestBed.configureTestingModule({ providers: [{ provide: MatDialog, useValue: { open } }] });
  });

  it('lets the user leave when nothing changed, without asking', () => {
    expect(runGuard({ hasUnsavedChanges: () => false })).toBe(true);
    expect(open).not.toHaveBeenCalled();
  });

  it.each([
    [true, true],
    [undefined, false],
  ])('asks when there are changes: dialog result %s → may leave %s', async (answer, expected) => {
    open.mockReturnValue({ afterClosed: () => of(answer) });

    const result = runGuard({ hasUnsavedChanges: () => true }) as Observable<boolean>;

    expect(await firstValueFrom(result)).toBe(expected);
  });
});
