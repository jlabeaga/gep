import { SecurityRole } from '../../api';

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
];
