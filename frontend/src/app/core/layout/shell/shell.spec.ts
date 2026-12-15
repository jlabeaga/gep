import { signal } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DashboardStore } from '../../dashboard/dashboard.store';
import { storeSession } from '../../../../testing/auth-testing';
import { ThemeService } from '../../theme/theme.service';
import { Shell } from './shell';

describe('Shell', () => {
  beforeEach(async () => {
    localStorage.clear();
    storeSession();
    await TestBed.configureTestingModule({
      imports: [Shell],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        // The real store would call the API: the menu only needs its counters
        {
          provide: DashboardStore,
          useValue: { weeksToSubmit: signal(2), pendingApproval: signal(0) },
        },
      ],
    }).compileComponents();
  });

  it('renders the title, the navigation and the user name', async () => {
    const fixture = TestBed.createComponent(Shell);
    await fixture.whenStable();

    const element: HTMLElement = fixture.nativeElement;
    expect(element.querySelector('.shell__title')?.textContent).toContain('GEP');
    expect(element.querySelectorAll('mat-nav-list a').length).toBeGreaterThan(0);
    expect(element.querySelector('[data-testid="user-menu"]')?.textContent).toContain('Ana');
  });

  it('toggles dark mode from the toolbar button', async () => {
    const fixture = TestBed.createComponent(Shell);
    await fixture.whenStable();
    const theme = TestBed.inject(ThemeService);
    const before = theme.darkMode();

    (fixture.nativeElement as HTMLElement)
      .querySelector<HTMLButtonElement>('[data-testid="theme-toggle"]')!
      .click();
    await fixture.whenStable();

    expect(theme.darkMode()).toBe(!before);
  });
});
