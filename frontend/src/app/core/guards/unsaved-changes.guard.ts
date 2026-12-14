import { inject } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { CanDeactivateFn } from '@angular/router';
import { map } from 'rxjs';
import { openConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';

/** Implemented by pages with forms that can lose changes when the user navigates away. */
export interface HasUnsavedChanges {
  hasUnsavedChanges(): boolean;
}

/**
 * CanDeactivate guard: asks for confirmation before leaving a page with unsaved changes. Returns
 * `true` synchronously when there is nothing to lose, or an Observable of the user's answer.
 *
 * Covers in-app navigation only; closing the tab or reloading is handled by the page itself with a
 * `beforeunload` listener.
 */
export const unsavedChangesGuard: CanDeactivateFn<HasUnsavedChanges> = (component) => {
  if (!component.hasUnsavedChanges()) {
    return true;
  }
  return openConfirmDialog(inject(MatDialog), {
    title: $localize`:@@unsavedChanges.title:Discard changes?`,
    message: $localize`:@@unsavedChanges.message:You have unsaved changes. If you leave this page they will be lost.`,
    confirmLabel: $localize`:@@unsavedChanges.discard:Discard`,
  }).pipe(map((confirmed) => confirmed === true));
};
