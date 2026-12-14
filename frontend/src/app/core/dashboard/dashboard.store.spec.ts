import { HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { MyDashboardResponse, SecurityRole } from '../api';
import { AuthStore } from '../auth/auth.store';
import { provideHttpTesting } from '../../../testing/http-testing';
import { DashboardStore } from './dashboard.store';

const MY: MyDashboardResponse = { draftWeeks: 2, rejectedWeeks: 1, submittedWeeks: 4, weeks: [] };

describe('DashboardStore', () => {
  function setUp(isManager: boolean) {
    TestBed.configureTestingModule({
      providers: [
        provideHttpTesting(),
        {
          provide: AuthStore,
          useValue: {
            isAuthenticated: () => true,
            isManager: () => isManager,
            role: () => (isManager ? SecurityRole.MANAGER : SecurityRole.EMPLOYEE),
          },
        },
      ],
    });
    const store = TestBed.inject(DashboardStore);
    TestBed.tick(); // runs the effect that loads the counters
    return { store, http: TestBed.inject(HttpTestingController) };
  }

  it('loads the employee counters and derives the weeks to submit', () => {
    const { store, http } = setUp(false);

    http.expectOne('/api/dashboard/me').flush(MY);
    http.expectNone('/api/dashboard/team');

    expect(store.weeksToSubmit()).toBe(3);
    expect(store.pendingApproval()).toBe(0);
  });

  it('also loads the team counters for managers, and refreshes on demand', () => {
    const { store, http } = setUp(true);
    http.expectOne('/api/dashboard/me').flush(MY);
    http.expectOne('/api/dashboard/team').flush({ pendingApproval: 12, weeks: [] });
    expect(store.pendingApproval()).toBe(12);

    store.refresh();
    http.expectOne('/api/dashboard/me').flush(MY);
    http.expectOne('/api/dashboard/team').flush({ pendingApproval: 11, weeks: [] });

    expect(store.pendingApproval()).toBe(11);
    http.verify();
  });
});
