import { HttpContext, HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  computed,
  effect,
  inject,
  input,
  signal,
} from '@angular/core';
import { rxResource, takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { provideNativeDateAdapter } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { Router, RouterLink } from '@angular/router';
import { filter, take } from 'rxjs';
import {
  DepartmentsService,
  EmployeeRequest,
  EmployeeResponse,
  EmployeesService,
  JobRole,
} from '../../../core/api';
import { HasUnsavedChanges } from '../../../core/guards/unsaved-changes.guard';
import { SKIP_ERROR_NOTIFICATION } from '../../../core/http/http-context';
import { errorMessage, problemOf } from '../../../core/notifications/error-messages';
import { NotificationService } from '../../../core/notifications/notification.service';
import {
  nationalIdValidator,
  normalizeNationalId,
} from '../../../shared/validators/national-id.validators';
import { emailAvailableValidator } from '../email-available.validator';
import { JOB_ROLE_LABELS, JOB_ROLES } from '../job-roles';

/** Server error codes shown next to a field instead of in a snackbar. */
const FIELD_ERRORS: Record<string, 'email' | 'nationalId'> = {
  EMPLOYEE_EMAIL_DUPLICATED: 'email',
  EMPLOYEE_NATIONAL_ID_DUPLICATED: 'nationalId',
};

/**
 * Hire (/employees/new) or edit (/employees/:id) an employee. A typed reactive form showing:
 * - synchronous validators: required, email format, DNI/NIE checksum, numeric range;
 * - an asynchronous validator against the backend (email already used);
 * - server errors mapped onto controls;
 * - unsaved changes protection (`HasUnsavedChanges` + the CanDeactivate guard in the routes).
 */
@Component({
  selector: 'gep-employee-form',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatButtonModule,
    MatProgressSpinnerModule,
  ],
  // The datepicker needs a DateAdapter: the native one works with JavaScript Date objects
  providers: [provideNativeDateAdapter()],
  templateUrl: './employee-form.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { '(window:beforeunload)': 'warnBeforeUnload($event)' },
})
export class EmployeeForm implements HasUnsavedChanges {
  private readonly api = inject(EmployeesService);
  private readonly departmentsApi = inject(DepartmentsService);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  /**
   * Route parameter `:id` as a number; undefined on /employees/new. (Not `numberAttribute`: it
   * turns a missing value into NaN, which would be sent to the API as "NaN".)
   */
  readonly id = input(undefined, {
    transform: (value: string | number | undefined) =>
      value === undefined ? undefined : Number(value),
  });

  protected readonly isNew = computed(() => !this.id());
  protected readonly jobRoles = JOB_ROLES;
  protected readonly jobRoleLabels = JOB_ROLE_LABELS;

  protected readonly departments = rxResource({
    stream: () => this.departmentsApi.listDepartments(),
    defaultValue: [],
  });

  /** The employee being edited. No params (new employee) → the resource stays idle. */
  protected readonly employee = rxResource({
    params: () => this.id() || undefined,
    stream: ({ params: id }) => this.api.getEmployee({ id }),
  });

  private readonly fb = inject(NonNullableFormBuilder);
  protected readonly form = this.fb.group({
    firstName: ['', [Validators.required, Validators.maxLength(80)]],
    lastName: ['', [Validators.required, Validators.maxLength(80)]],
    nationalId: ['', [Validators.required, nationalIdValidator]],
    email: this.fb.control('', {
      validators: [Validators.required, Validators.email, Validators.maxLength(254)],
      asyncValidators: emailAvailableValidator(this.api, () => this.id()),
    }),
    jobRole: [null as JobRole | null, Validators.required],
    departmentId: [null as number | null, Validators.required],
    hourlyCost: [
      null as number | null,
      [Validators.required, Validators.min(0), Validators.max(9999.99)],
    ],
    hireDate: [null as Date | null, Validators.required],
  });

  protected readonly saving = signal(false);
  private version: number | undefined;

  constructor() {
    // Zoneless change detection doesn't run when an async validator finishes (it is not a DOM
    // event nor a signal), so the view is marked for check whenever the form status changes
    const changeDetector = inject(ChangeDetectorRef);
    this.form.statusChanges
      .pipe(takeUntilDestroyed())
      .subscribe(() => changeDetector.markForCheck());

    // Fill the form when the employee arrives (also after navigating to another employee)
    effect(() => {
      if (this.employee.hasValue()) {
        this.load(this.employee.value());
      }
    });
  }

  hasUnsavedChanges(): boolean {
    return this.form.dirty && !this.saving();
  }

  protected warnBeforeUnload(event: BeforeUnloadEvent): void {
    if (this.hasUnsavedChanges()) {
      event.preventDefault(); // the browser shows its own "leave site?" dialog
    }
  }

  protected save(): void {
    if (this.form.pending) {
      // An async validation is still running: submit when it finishes
      this.form.statusChanges
        .pipe(
          filter((status) => status !== 'PENDING'),
          take(1),
        )
        .subscribe(() => this.save());
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const request = this.toRequest();
    const options = { context: new HttpContext().set(SKIP_ERROR_NOTIFICATION, true) };
    const id = this.id();
    const save$ = id
      ? this.api.updateEmployee({ id, employeeRequest: request }, 'body', false, options)
      : this.api.hireEmployee({ employeeRequest: request }, 'body', false, options);

    save$.subscribe({
      next: (saved) => {
        this.form.markAsPristine();
        this.notifications.success(
          $localize`:@@employees.saved:${saved.fullName}:NAME: has been saved.`,
        );
        void this.router.navigate(['/employees']);
      },
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        const field = FIELD_ERRORS[problemOf(error)?.code ?? ''];
        if (field) {
          this.form.controls[field].setErrors({ duplicated: true });
          this.form.controls[field].markAsTouched();
        } else {
          this.notifications.error(errorMessage(error));
        }
      },
    });
  }

  private load(employee: EmployeeResponse): void {
    this.version = employee.version;
    this.form.reset({
      firstName: employee.firstName,
      lastName: employee.lastName,
      nationalId: employee.nationalId,
      email: employee.email,
      jobRole: employee.jobRole,
      departmentId: employee.departmentId,
      hourlyCost: employee.hourlyCost,
      hireDate: parseIsoDate(employee.hireDate),
    });
  }

  private toRequest(): EmployeeRequest {
    const value = this.form.getRawValue();
    return {
      firstName: value.firstName.trim(),
      lastName: value.lastName.trim(),
      nationalId: normalizeNationalId(value.nationalId),
      email: value.email.trim(),
      // The validators guarantee these are not null
      jobRole: value.jobRole!,
      departmentId: value.departmentId!,
      hourlyCost: value.hourlyCost!,
      hireDate: toIsoDate(value.hireDate!),
      version: this.version,
    };
  }
}

/**
 * The API exchanges dates as 'yyyy-MM-dd'. Use the local date parts: `toISOString()` converts to
 * UTC and could return the previous day.
 */
export function toIsoDate(date: Date): string {
  const pad = (value: number) => String(value).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

/** 'yyyy-MM-dd' → local midnight. `new Date('2024-01-15')` would be UTC midnight instead. */
export function parseIsoDate(value: string): Date {
  const [year, month, day] = value.split('-').map(Number);
  return new Date(year, month - 1, day);
}
