import { Directive, TemplateRef, ViewContainerRef, effect, inject, input } from '@angular/core';
import { SecurityRole } from '../api';
import { AuthStore } from './auth.store';

/**
 * Structural directive that renders its element only for users with a role (or a higher one):
 *
 *   <button *gepHasRole="'ADMIN'">Delete</button>
 *
 * The `*` syntax is sugar for wrapping the element in an <ng-template>: the directive receives
 * that template and decides whether to create a view from it. Because it reads signals inside an
 * effect, the element appears or disappears by itself when the user logs in or out.
 */
@Directive({ selector: '[gepHasRole]' })
export class HasRoleDirective {
  private readonly auth = inject(AuthStore);
  private readonly template = inject(TemplateRef<unknown>);
  private readonly viewContainer = inject(ViewContainerRef);

  readonly gepHasRole = input.required<SecurityRole | `${SecurityRole}`>();

  private rendered = false;

  constructor() {
    effect(() => {
      const allowed = this.auth.hasRole(this.gepHasRole() as SecurityRole);
      if (allowed && !this.rendered) {
        this.viewContainer.createEmbeddedView(this.template);
        this.rendered = true;
      } else if (!allowed && this.rendered) {
        this.viewContainer.clear();
        this.rendered = false;
      }
    });
  }
}
