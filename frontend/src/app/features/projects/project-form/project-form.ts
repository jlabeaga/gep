import { DecimalPipe } from '@angular/common';
import { HttpContext, HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  computed,
  effect,
  inject,
  input,
  signal,
} from '@angular/core';
import { rxResource, toSignal } from '@angular/core/rxjs-interop';
import {
  FormArray,
  FormControl,
  FormGroup,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { provideNativeDateAdapter } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Router, RouterLink } from '@angular/router';
import { map, startWith } from 'rxjs';
import {
  ClientsService,
  JobRole,
  ProjectRequest,
  ProjectResponse,
  ProjectsService,
} from '../../../core/api';
import { HasUnsavedChanges } from '../../../core/guards/unsaved-changes.guard';
import { SKIP_ERROR_NOTIFICATION } from '../../../core/http/http-context';
import { errorMessage, problemOf } from '../../../core/notifications/error-messages';
import { NotificationService } from '../../../core/notifications/notification.service';
import {
  parseIsoDate,
  parseIsoDateOrNull,
  toIsoDate,
  toIsoDateOrUndefined,
} from '../../../shared/dates';
import { CODE_PATTERN } from '../../catalogs/catalog-item-dialog/catalog-item-dialog';
import { JOB_ROLE_LABELS, JOB_ROLES } from '../../employees/job-roles';
import { dateRange, uniqueJobRoles } from './rates.validators';

type RateRow = FormGroup<{
  jobRole: FormControl<JobRole | null>;
  hourlyRate: FormControl<number | null>;
}>;

/**
 * Create (/projects/new) or edit (/projects/:id) a project. The rates are an editable table backed
 * by a FormArray: rows are added and removed at runtime, each row is a FormGroup, and validators
 * work per row (required, range) and across rows (a job role only once).
 */
@Component({
  selector: 'gep-project-form',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    DecimalPipe,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
  ],
  providers: [provideNativeDateAdapter()],
  templateUrl: './project-form.html',
  styleUrl: './project-form.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProjectForm implements HasUnsavedChanges {
  private readonly api = inject(ProjectsService);
  private readonly clientsApi = inject(ClientsService);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input(undefined, {
    transform: (value: string | number | undefined) =>
      value === undefined ? undefined : Number(value),
  });

  protected readonly isNew = computed(() => !this.id());
  protected readonly jobRoles = JOB_ROLES;
  protected readonly jobRoleLabels = JOB_ROLE_LABELS;

  protected readonly clients = rxResource({
    stream: () => this.clientsApi.listClients(),
    defaultValue: [],
  });

  protected readonly project = rxResource({
    params: () => this.id() || undefined,
    stream: ({ params: id }) => this.api.getProject({ id }),
  });

  protected readonly form = this.fb.group(
    {
      code: ['', [Validators.required, Validators.pattern(CODE_PATTERN)]],
      name: ['', [Validators.required, Validators.maxLength(150)]],
      clientId: [null as number | null, Validators.required],
      startDate: [null as Date | null, Validators.required],
      endDate: [null as Date | null],
      rates: this.fb.array<RateRow>([], uniqueJobRoles),
    },
    { validators: dateRange('startDate', 'endDate') },
  );

  protected get rates(): FormArray<RateRow> {
    return this.form.controls.rates;
  }

  /**
   * Form values as a signal (toSignal over valueChanges), so `computed` can derive data from what
   * the user is typing: here the roles still without a rate and the average rate.
   */
  private readonly rateValues = toSignal(
    this.rates.valueChanges.pipe(
      startWith(this.rates.value),
      map(() => this.rates.getRawValue()),
    ),
    { requireSync: true },
  );

  protected readonly missingRoles = computed(() => {
    const used = new Set(this.rateValues().map((rate) => rate.jobRole));
    return JOB_ROLES.filter((role) => !used.has(role));
  });

  protected readonly averageRate = computed(() => {
    const values = this.rateValues()
      .map((rate) => rate.hourlyRate)
      .filter((value): value is number => typeof value === 'number');
    return values.length ? values.reduce((sum, value) => sum + value, 0) / values.length : null;
  });

  protected readonly saving = signal(false);
  private version: number | undefined;

  constructor() {
    effect(() => {
      if (this.project.hasValue()) {
        this.load(this.project.value());
      }
    });
  }

  hasUnsavedChanges(): boolean {
    return this.form.dirty && !this.saving();
  }

  protected addRate(jobRole: JobRole | null = null, hourlyRate: number | null = null): void {
    this.rates.push(this.rateRow(jobRole, hourlyRate));
    this.rates.markAsDirty();
  }

  /** Adds one row per job role that has no rate yet. */
  protected addMissingRates(): void {
    this.missingRoles().forEach((role) => this.addRate(role));
  }

  protected removeRate(index: number): void {
    this.rates.removeAt(index);
    this.rates.markAsDirty();
  }

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const options = { context: new HttpContext().set(SKIP_ERROR_NOTIFICATION, true) };
    const request = this.toRequest();
    const id = this.id();
    const save$ = id
      ? this.api.updateProject({ id, projectRequest: request }, 'body', false, options)
      : this.api.createProject({ projectRequest: request }, 'body', false, options);

    save$.subscribe({
      next: (saved) => {
        this.form.markAsPristine();
        this.notifications.success($localize`:@@catalog.saved:"${saved.name}:NAME:" saved.`);
        void this.router.navigate(['/projects']);
      },
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        if (problemOf(error)?.code === 'PROJECT_CODE_DUPLICATED') {
          this.form.controls.code.setErrors({ duplicated: true });
          this.form.controls.code.markAsTouched();
        } else {
          this.notifications.error(errorMessage(error));
        }
      },
    });
  }

  private rateRow(jobRole: JobRole | null, hourlyRate: number | null): RateRow {
    return this.fb.group({
      jobRole: this.fb.control<JobRole | null>(jobRole, Validators.required),
      hourlyRate: this.fb.control<number | null>(hourlyRate, [
        Validators.required,
        Validators.min(0),
        Validators.max(9999.99),
      ]),
    });
  }

  private load(project: ProjectResponse): void {
    this.version = project.version;
    this.rates.clear({ emitEvent: false });
    project.rates.forEach((rate) =>
      this.rates.push(this.rateRow(rate.jobRole, rate.hourlyRate), { emitEvent: false }),
    );
    this.form.reset({
      code: project.code,
      name: project.name,
      clientId: project.clientId,
      startDate: parseIsoDate(project.startDate),
      endDate: parseIsoDateOrNull(project.endDate),
      rates: project.rates.map((rate) => ({ jobRole: rate.jobRole, hourlyRate: rate.hourlyRate })),
    });
  }

  private toRequest(): ProjectRequest {
    const value = this.form.getRawValue();
    return {
      code: value.code.trim(),
      name: value.name.trim(),
      clientId: value.clientId!,
      startDate: toIsoDate(value.startDate!),
      endDate: toIsoDateOrUndefined(value.endDate),
      rates: value.rates.map((rate) => ({ jobRole: rate.jobRole!, hourlyRate: rate.hourlyRate! })),
      version: this.version,
    };
  }
}
