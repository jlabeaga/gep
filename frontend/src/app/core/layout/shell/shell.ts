import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';
import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatMenuModule } from '@angular/material/menu';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { map } from 'rxjs';
import { LanguageService } from '../../i18n/language.service';
import { ThemeService } from '../../theme/theme.service';

interface NavItem {
  path: string;
  icon: string;
  label: string;
}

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
  ],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Shell {
  protected readonly theme = inject(ThemeService);
  protected readonly language = inject(LanguageService);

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

  protected readonly navItems: NavItem[] = [
    { path: '/', icon: 'home', label: $localize`:@@nav.home:Home` },
  ];
}
