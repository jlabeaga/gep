import { DatePipe } from '@angular/common';
import { httpResource } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink } from '@angular/router';
import { ClientResponse, PageResponseProjectResponse } from '../../../core/api';
import { HasRoleDirective } from '../../../core/auth/has-role.directive';
import { toIsoDate } from '../../../shared/dates';
import { debouncedSignal } from '../../../shared/signals';

/**
 * Project list with `httpResource` whose request depends on signals: when the (debounced) search
 * text, the client or the "open today" toggle change, the URL parameters change and the resource
 * fetches again, cancelling the previous request. Compare with the employee list, which builds the
 * same behaviour with an explicit RxJS pipeline.
 */
@Component({
  selector: 'gep-project-list',
  imports: [
    RouterLink,
    DatePipe,
    MatTableModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
    MatProgressBarModule,
    HasRoleDirective,
  ],
  templateUrl: './project-list.html',
  styleUrl: './project-list.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProjectList {
  protected readonly search = signal('');
  private readonly debouncedSearch = debouncedSignal(this.search, 300);
  protected readonly clientId = signal<number | null>(null);
  protected readonly onlyOpen = signal(true);

  protected readonly clients = httpResource<ClientResponse[]>(() => '/api/clients', {
    defaultValue: [],
  });

  protected readonly projects = httpResource<PageResponseProjectResponse>(() => ({
    url: '/api/projects',
    params: {
      size: 100,
      ...(this.debouncedSearch() && { search: this.debouncedSearch() }),
      ...(this.clientId() !== null && { clientId: this.clientId()! }),
      ...(this.onlyOpen() && { openOn: toIsoDate(new Date()) }),
    },
  }));

  protected readonly rows = computed(() =>
    this.projects.hasValue() ? this.projects.value().content : [],
  );

  protected readonly columns = [
    'code',
    'name',
    'client',
    'startDate',
    'endDate',
    'rates',
    'actions',
  ];
}
