import { SecurityRole } from '../../api';
import { CATALOG_KINDS, CATALOG_LABELS } from '../../../features/catalogs/catalog-kind';

export interface NavItem {
  path: string;
  icon: string;
  label: string;
  /** Minimum role to see the entry; none = every logged in user. */
  role?: SecurityRole;
  /** Exact match for the active style (only needed for the root path). */
  exact?: boolean;
}

/** Side menu entries. Each feature phase adds its own. */
export const NAV_ITEMS: NavItem[] = [
  { path: '/', icon: 'home', label: $localize`:@@nav.home:Home`, exact: true },
  {
    path: '/timesheets/mine',
    icon: 'edit_calendar',
    label: $localize`:@@nav.myTimesheet:My timesheet`,
  },
  {
    path: '/timesheets/review',
    icon: 'fact_check',
    label: $localize`:@@nav.timesheetReview:Timesheet review`,
    role: SecurityRole.MANAGER,
  },
  {
    path: '/employees',
    icon: 'badge',
    label: $localize`:@@nav.employees:Employees`,
    role: SecurityRole.MANAGER,
  },
  {
    path: '/projects',
    icon: 'work',
    label: $localize`:@@nav.projects:Projects`,
    role: SecurityRole.MANAGER,
  },
  {
    path: '/clients',
    icon: 'business',
    label: $localize`:@@nav.clients:Clients`,
    role: SecurityRole.ADMIN,
  },
  ...CATALOG_KINDS.map((kind) => ({
    path: `/catalogs/${kind}`,
    icon: CATALOG_LABELS[kind].icon,
    label: CATALOG_LABELS[kind].title,
    role: SecurityRole.ADMIN,
  })),
];
