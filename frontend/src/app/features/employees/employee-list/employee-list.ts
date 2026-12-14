import { CurrencyPipe, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { rxResource, takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSortModule, Sort } from '@angular/material/sort';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink } from '@angular/router';
import {
  BehaviorSubject,
  Subject,
  catchError,
  combineLatest,
  debounceTime,
  distinctUntilChanged,
  finalize,
  map,
  of,
  startWith,
  switchMap,
} from 'rxjs';
import {
  DepartmentsService,
  EmployeeResponse,
  EmployeesService,
  JobRole,
  PageResponseEmployeeResponse,
  SortDirection,
} from '../../../core/api';
import { HasRoleDirective } from '../../../core/auth/has-role.directive';
import { NotificationService } from '../../../core/notifications/notification.service';
import { JOB_ROLE_LABELS } from '../job-roles';

/** Wait after the last keystroke before searching. */
export const SEARCH_DEBOUNCE_MS = 300;
export const PAGE_SIZES = [10, 20, 50];

type StatusFilter = 'ACTIVE' | 'INACTIVE' | 'ALL';

interface Criteria {
  search: string;
  departmentId: number | null;
  status: StatusFilter;
  sort: Sort;
}

const ACTIVE_FILTER: Record<StatusFilter, boolean | undefined> = {
  ACTIVE: true,
  INACTIVE: false,
  ALL: undefined,
};

/**
 * Server-side search, filters, sorting and pagination, composed with RxJS:
 *
 *   search text ─ debounceTime ─ distinctUntilChanged ─┐
 *   department / status filters ───────────────────────┼─ combineLatest ─ switchMap(page$) ─ switchMap(api)
 *   sort ──────────────────────────────────────────────┘
 *
 * - `debounceTime` waits until the user stops typing: one request instead of one per keystroke.
 * - `switchMap` cancels the previous request when a new one starts, so a slow, stale response can
 *   never overwrite a newer one.
 * - Changing the criteria restarts the inner page stream, which goes back to the first page.
 * - `toSignal` exposes the result to the template; it subscribes and unsubscribes automatically.
 */
@Component({
  selector: 'gep-employee-list',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    CurrencyPipe,
    DatePipe,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
    MatButtonModule,
    MatTooltipModule,
    MatProgressBarModule,
    HasRoleDirective,
  ],
  templateUrl: './employee-list.html',
  styleUrl: './employee-list.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EmployeeList {
  private readonly api = inject(EmployeesService);
  private readonly notifications = inject(NotificationService);
  private readonly departmentsApi = inject(DepartmentsService);

  protected readonly pageSizes = PAGE_SIZES;
  protected readonly columns = [
    'name',
    'email',
    'department',
    'jobRole',
    'hireDate',
    'hourlyCost',
    'status',
    'actions',
  ];

  /** Options of the department filter: a simple read, so a resource is enough. */
  protected readonly departments = rxResource({
    stream: () => this.departmentsApi.listDepartments(),
    defaultValue: [],
  });

  protected readonly searchControl = new FormControl('', { nonNullable: true });
  protected readonly filters = new FormGroup({
    departmentId: new FormControl<number | null>(null),
    status: new FormControl<StatusFilter>('ACTIVE', { nonNullable: true }),
  });

  private readonly sort$ = new BehaviorSubject<Sort>({ active: 'name', direction: 'asc' });
  private readonly page$ = new Subject<PageEvent>();
  /** Emits to repeat the current query (after activating/deactivating an employee). */
  private readonly refresh$ = new Subject<void>();

  protected readonly pageSize = signal(PAGE_SIZES[1]);
  protected readonly loading = signal(false);

  private readonly criteria$ = combineLatest({
    search: this.searchControl.valueChanges.pipe(
      startWith(this.searchControl.value),
      debounceTime(SEARCH_DEBOUNCE_MS),
      map((text) => text.trim()),
      distinctUntilChanged(),
    ),
    departmentId: this.filters.controls.departmentId.valueChanges.pipe(startWith(null)),
    status: this.filters.controls.status.valueChanges.pipe(startWith(this.filters.value.status!)),
    sort: this.sort$,
  });

  protected readonly page = toSignal(
    this.criteria$.pipe(
      // New criteria → back to page 0; then follow the paginator until the criteria change again
      switchMap((criteria) =>
        this.page$.pipe(
          map((event) => event.pageIndex),
          startWith(0),
          switchMap((pageIndex) =>
            this.refresh$.pipe(
              startWith(undefined),
              map(() => pageIndex),
            ),
          ),
          map((pageIndex) => ({ criteria, pageIndex })),
        ),
      ),
      switchMap(({ criteria, pageIndex }) => this.search(criteria, pageIndex)),
      takeUntilDestroyed(),
    ),
  );

  /** Typed lookup: table row variables (`let employee`) are `any` in templates. */
  protected jobRoleLabel(role: JobRole): string {
    return JOB_ROLE_LABELS[role];
  }

  protected sortChanged(sort: Sort): void {
    this.sort$.next(sort.direction ? sort : { active: 'name', direction: 'asc' });
  }

  protected pageChanged(event: PageEvent): void {
    this.pageSize.set(event.pageSize);
    this.page$.next(event);
  }

  protected setActive(employee: EmployeeResponse, active: boolean): void {
    const request = active
      ? this.api.activateEmployee({ id: employee.id })
      : this.api.deactivateEmployee({ id: employee.id });
    request.subscribe((updated) => {
      this.notifications.success(
        updated.active
          ? $localize`:@@employees.activated:${updated.fullName}:NAME: has been reactivated.`
          : $localize`:@@employees.deactivated:${updated.fullName}:NAME: has been deactivated.`,
      );
      this.refresh$.next();
    });
  }

  private search(criteria: Criteria, pageIndex: number) {
    this.loading.set(true);
    return this.api
      .searchEmployees({
        search: criteria.search || undefined,
        departmentId: criteria.departmentId ?? undefined,
        active: ACTIVE_FILTER[criteria.status],
        page: pageIndex,
        size: this.pageSize(),
        sort: criteria.sort.active,
        direction: criteria.sort.direction === 'desc' ? SortDirection.DESC : SortDirection.ASC,
      })
      .pipe(
        // An error must not complete the outer stream, or the search would stop working
        catchError(() => of(EMPTY_PAGE)),
        finalize(() => this.loading.set(false)),
      );
  }
}

const EMPTY_PAGE: PageResponseEmployeeResponse = {
  content: [],
  page: 0,
  size: 0,
  totalElements: 0,
  totalPages: 0,
};
