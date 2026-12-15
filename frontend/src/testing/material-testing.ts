import { Provider } from '@angular/core';
import { MATERIAL_ANIMATIONS } from '@angular/material/core';

/**
 * Disables Material animations. Needed by tests that close dialogs, menus...: jsdom never fires the
 * `animationend` events Material waits for, so `afterClosed()` would never emit.
 */
export function provideNoAnimations(): Provider {
  return { provide: MATERIAL_ANIMATIONS, useValue: { animationsDisabled: true } };
}
