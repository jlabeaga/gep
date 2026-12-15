import { ChangeDetectionStrategy, Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'gep-not-found',
  imports: [RouterLink, MatButtonModule],
  template: `
    <section class="not-found">
      <h1 i18n="@@notFound.title">Page not found</h1>
      <p i18n="@@notFound.description">The page you are looking for does not exist.</p>
      <a mat-flat-button routerLink="/" i18n="@@notFound.back">Back to home</a>
    </section>
  `,
  styles: `
    .not-found {
      display: grid;
      place-items: center;
      gap: 16px;
      padding: 64px 16px;
      text-align: center;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NotFound {}
