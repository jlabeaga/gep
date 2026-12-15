import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Shell } from './shell';
import { ThemeService } from '../../theme/theme.service';

describe('Shell', () => {
  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [Shell],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('renders the title and the navigation', async () => {
    const fixture = TestBed.createComponent(Shell);
    await fixture.whenStable();

    const element: HTMLElement = fixture.nativeElement;
    expect(element.querySelector('.shell__title')?.textContent).toContain('GEP');
    expect(element.querySelectorAll('mat-nav-list a').length).toBeGreaterThan(0);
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
