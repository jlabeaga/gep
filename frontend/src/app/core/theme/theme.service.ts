import { DOCUMENT, Injectable, effect, inject, signal } from '@angular/core';

const STORAGE_KEY = 'gep.theme';

/**
 * Light / dark theme, kept in a signal.
 *
 * - `darkMode` is the single source of truth; components read it and call `toggle()`.
 * - An `effect()` mirrors the signal to the outside world (a CSS class on `<body>` and
 *   localStorage). Effects are meant exactly for this: syncing signals with non-signal APIs.
 */
@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly document = inject(DOCUMENT);

  private readonly darkModeState = signal(this.initialDarkMode());

  /** Read-only view: only this service can change the theme. */
  readonly darkMode = this.darkModeState.asReadonly();

  constructor() {
    effect(() => {
      const dark = this.darkModeState();
      this.document.body.classList.toggle('dark-theme', dark);
      localStorage.setItem(STORAGE_KEY, dark ? 'dark' : 'light');
    });
  }

  toggle(): void {
    this.darkModeState.update((dark) => !dark);
  }

  /** Saved preference first, then the operating system preference. */
  private initialDarkMode(): boolean {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved) {
      return saved === 'dark';
    }
    return this.document.defaultView?.matchMedia?.('(prefers-color-scheme: dark)').matches ?? false;
  }
}
