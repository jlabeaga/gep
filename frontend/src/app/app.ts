import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

/**
 * Root component: only hosts the router. The application chrome (toolbar, side menu) lives in
 * `Shell`, a layout route, so pages like login can render without it.
 */
@Component({
  selector: 'gep-root',
  imports: [RouterOutlet],
  template: '<router-outlet />',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class App {}
