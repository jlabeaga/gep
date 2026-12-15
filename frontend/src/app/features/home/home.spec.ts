import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { MyDashboardResponse, SecurityRole, TeamDashboardResponse } from '../../core/api';
import { AuthStore } from '../../core/auth/auth.store';
import { DashboardStore } from '../../core/dashboard/dashboard.store';
import { BarChart } from '../../shared/chart/bar-chart';
import { BarChartStub } from '../../shared/chart/bar-chart.stub';
import { Home } from './home';

const WEEK = { weekStart: '2026-12-07', projectHours: 30, activityHours: 2, vacationHours: 8 };

describe('Home', () => {
  let fixture: ComponentFixture<Home>;
  const my = signal<MyDashboardResponse | null>({
    draftWeeks: 1,
    rejectedWeeks: 1,
    submittedWeeks: 3,
    weeks: [WEEK],
  });
  const team = signal<TeamDashboardResponse | null>(null);
  const role = signal(SecurityRole.EMPLOYEE);

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: AuthStore,
          useValue: {
            user: () => ({ displayName: 'Marta López' }),
            hasRole: (required: SecurityRole) =>
              required === SecurityRole.EMPLOYEE || role() !== SecurityRole.EMPLOYEE,
          },
        },
        // A store made of plain signals: the page only reads them
        {
          provide: DashboardStore,
          useValue: { my, team, weeksToSubmit: signal(2), pendingApproval: signal(7) },
        },
      ],
    });
    TestBed.overrideComponent(Home, {
      remove: { imports: [BarChart] },
      add: { imports: [BarChartStub] },
    });
    fixture = TestBed.createComponent(Home);
    await fixture.whenStable();
  });

  it('shows the employee counters and the hours of the latest week', () => {
    const text = fixture.nativeElement.textContent;

    expect(
      fixture.nativeElement.querySelector('[data-testid="weeks-to-submit"]').textContent,
    ).toContain('2');
    expect(text).toContain('1 sent back by your manager');
    expect(text).toContain('40');
    expect(text).not.toContain('pending approval');
  });
});
