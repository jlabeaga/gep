import { Injectable, computed, effect, inject, signal, untracked } from '@angular/core';
import { MyDashboardResponse, ReportsService, TeamDashboardResponse } from '../api';
import { AuthStore } from '../auth/auth.store';

/**
 * Dashboard counters shared by the whole app: the home page shows them and the side menu shows
 * badges with them ("3 weeks to submit", "12 pending approval").
 *
 * State lives in private writable signals exposed read-only, with `computed` for derived values.
 * Screens that change timesheets call `refresh()` after their action, and every place that reads
 * the counters updates at once, without reloading the page.
 */
@Injectable({ providedIn: 'root' })
export class DashboardStore {
  private readonly api = inject(ReportsService);
  private readonly auth = inject(AuthStore);

  private readonly myState = signal<MyDashboardResponse | null>(null);
  private readonly teamState = signal<TeamDashboardResponse | null>(null);

  readonly my = this.myState.asReadonly();
  readonly team = this.teamState.asReadonly();

  /** Weeks the employee still has to send: drafts and the ones sent back. */
  readonly weeksToSubmit = computed(() => {
    const my = this.myState();
    return my ? my.draftWeeks + my.rejectedWeeks : 0;
  });

  readonly pendingApproval = computed(() => this.teamState()?.pendingApproval ?? 0);

  constructor() {
    // Load on login, forget on logout (and never show one user's counters to the next)
    effect(() => {
      const loggedIn = this.auth.isAuthenticated();
      untracked(() => (loggedIn ? this.refresh() : this.clear()));
    });
  }

  refresh(): void {
    this.api.myDashboard().subscribe((my) => this.myState.set(my));
    if (this.auth.isManager()) {
      this.api.teamDashboard().subscribe((team) => this.teamState.set(team));
    } else {
      this.teamState.set(null);
    }
  }

  private clear(): void {
    this.myState.set(null);
    this.teamState.set(null);
  }
}
