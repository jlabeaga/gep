import { ChangeDetectionStrategy, Component } from '@angular/core';
import { MatCardModule } from '@angular/material/card';

/** Landing page. Replaced by the dashboard in phase 6. */
@Component({
  selector: 'gep-home',
  imports: [MatCardModule],
  template: `
    <mat-card appearance="outlined">
      <mat-card-header>
        <mat-card-title i18n="@@home.title">Welcome to GEP</mat-card-title>
      </mat-card-header>
      <mat-card-content>
        <p i18n="@@home.description">
          Manage employees, projects and timesheets, and analyse hours and profitability.
        </p>
      </mat-card-content>
    </mat-card>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Home {}
