import { TestBed } from '@angular/core/testing';
import { ThemeService } from './theme.service';

describe('ThemeService', () => {
  beforeEach(() => localStorage.clear());

  it('restores the saved preference', () => {
    localStorage.setItem('gep.theme', 'dark');

    const service = TestBed.inject(ThemeService);

    expect(service.darkMode()).toBe(true);
  });

  it('toggles the signal and syncs body class and storage through the effect', () => {
    localStorage.setItem('gep.theme', 'light');
    const service = TestBed.inject(ThemeService);

    service.toggle();
    // Effects run during change detection; TestBed.tick() runs it synchronously in the test.
    TestBed.tick();

    expect(service.darkMode()).toBe(true);
    expect(document.body.classList.contains('dark-theme')).toBe(true);
    expect(localStorage.getItem('gep.theme')).toBe('dark');
  });
});
