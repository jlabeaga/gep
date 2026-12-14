import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';
import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatMenuModule } from '@angular/material/menu';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { map } from 'rxjs';
import { SecurityRole } from '../../api';
import { DashboardStore } from '../../dashboard/dashboard.store';
import { AuthStore } from '../../auth/auth.store';
import { LoadingService } from '../../http/loading.service';
import { LanguageService } from '../../i18n/language.service';
import { ThemeService } from '../../theme/theme.service';
import { NAV_ITEMS, NavItem } from './nav-items';

/**
 * Application layout: toolbar + side navigation + routed content.
 *
 * Responsive behaviour: on small screens (handset) the side menu floats over the content and is
 * closed by default; on larger screens it is docked and always open.
 */
@Component({
  selector: 'gep-shell',
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatSidenavModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatMenuModule,
    MatTooltipModule,
    MatDividerModule,
    MatProgressBarModule,
  ],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Shell {
  protected readonly theme = inject(ThemeService);
  protected readonly language = inject(LanguageService);
  protected readonly auth = inject(AuthStore);
  private readonly dashboard = inject(DashboardStore);
  protected readonly loading = inject(LoadingService).loading;

  /**
   * BreakpointObserver emits an Observable; `toSignal` converts it into a signal so the template
   * reads it like any other signal, and the subscription is cleaned up automatically.
   */
  protected readonly isHandset = toSignal(
    inject(BreakpointObserver)
      .observe(Breakpoints.Handset)
      .pipe(map((state) => state.matches)),
    { initialValue: false },
  );

  /** Menu entries visible for the current user; recomputed when the user (signal) changes. */
  protected readonly navItems = computed(() =>
    NAV_ITEMS.filter((item) => !item.role || this.auth.hasRole(item.role)),
  );

  protected readonly roleLabels: Record<SecurityRole, string> = {
    [SecurityRole.ADMIN]: $localize`:@@role.ADMIN:Administrator`,
    [SecurityRole.MANAGER]: $localize`:@@role.MANAGER:Manager`,
    [SecurityRole.EMPLOYEE]: $localize`:@@role.EMPLOYEE:Employee`,
  };

  /** Badge of a menu entry: a dashboard counter read from signals, so it updates by itself. */
  protected badge(item: NavItem): number {
    return item.badge ? this.dashboard[item.badge]() : 0;
  }
}
