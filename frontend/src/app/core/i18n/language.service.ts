import { DOCUMENT, Injectable, LOCALE_ID, inject } from '@angular/core';

export interface Language {
  code: string;
  label: string;
}

/**
 * Language switching with @angular/localize.
 *
 * Angular's built-in i18n translates templates at build time: there is one build per language,
 * served under its own path (`/en/`, `/es/`). Changing language therefore means loading the
 * other build, i.e. navigating to the same route under another prefix.
 *
 * With `ng serve` only one language is built (`npm start` or `npm run start:es`), so switching is
 * only available in the production build (see `isSwitchingSupported`).
 */
@Injectable({ providedIn: 'root' })
export class LanguageService {
  private readonly document = inject(DOCUMENT);

  /** Locale of the current build, inlined by the compiler ('en' or 'es'). */
  readonly current = inject(LOCALE_ID);

  readonly languages: Language[] = [
    { code: 'en', label: 'English' },
    { code: 'es', label: 'Español' },
  ];

  /** True when the app is served under a language prefix (production build). */
  isSwitchingSupported(): boolean {
    return this.languagePrefix() !== null;
  }

  switchTo(code: string): void {
    const prefix = this.languagePrefix();
    if (prefix === null || code === this.current) {
      return;
    }
    const { pathname, search, hash } = this.document.location;
    this.document.location.assign(pathname.replace(`/${prefix}/`, `/${code}/`) + search + hash);
  }

  private languagePrefix(): string | null {
    const match = /\/(en|es)\/?$/.exec(new URL(this.document.baseURI).pathname);
    return match ? match[1] : null;
  }
}
