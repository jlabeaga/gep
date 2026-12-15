import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { AuthStore } from '../../core/auth/auth.store';
import { HasRoleDirective } from '../../core/auth/has-role.directive';

/** Landing page. Becomes the dashboard in phase 6. */
@Component({
  selector: 'gep-home',
  imports: [MatCardModule, MatIconModule, HasRoleDirective],
  template: `
    <div class="page-header">
      <h1 i18n="@@home.greeting">Hello, {{ auth.user()?.displayName }}</h1>
    </div>

    <section class="home__cards">
      <mat-card appearance="outlined">
        <mat-card-header>
          <mat-icon mat-card-avatar>schedule</mat-icon>
          <mat-card-title i18n="@@home.employee.title">Your timesheets</mat-card-title>
        </mat-card-header>
        <mat-card-content i18n="@@home.employee.text">
          Log the hours you work on projects, training and vacation, week by week.
        </mat-card-content>
      </mat-card>

      <!-- Only managers (and admins, via the role hierarchy) see this card -->
      <mat-card appearance="outlined" *gepHasRole="'MANAGER'" data-testid="manager-card">
        <mat-card-header>
          <mat-icon mat-card-avatar>fact_check</mat-icon>
          <mat-card-title i18n="@@home.manager.title">Approvals and reports</mat-card-title>
        </mat-card-header>
        <mat-card-content i18n="@@home.manager.text">
          Approve, reject and invoice timesheets, and analyse hours and profitability.
        </mat-card-content>
      </mat-card>

      <mat-card appearance="outlined" *gepHasRole="'ADMIN'" data-testid="admin-card">
        <mat-card-header>
          <mat-icon mat-card-avatar>admin_panel_settings</mat-icon>
          <mat-card-title i18n="@@home.admin.title">Administration</mat-card-title>
        </mat-card-header>
        <mat-card-content i18n="@@home.admin.text">
          Manage employees, clients, projects, rates and catalogs.
        </mat-card-content>
      </mat-card>
    </section>
  `,
  styles: `
    .home__cards {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
      gap: 16px;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Home {
  protected readonly auth = inject(AuthStore);
}
