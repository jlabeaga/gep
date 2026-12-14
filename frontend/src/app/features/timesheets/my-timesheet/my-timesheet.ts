import { DatePipe, DecimalPipe } from '@angular/common';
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
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Router, RouterLink } from '@angular/router';
import { EMPTY, Observable, filter, finalize, map, of, startWith, switchMap, tap } from 'rxjs';
import {
  ActivitiesService,
  AssignmentsService,
  EntryType,
  TimesheetLineRequest,
  TimesheetResponse,
  TimesheetsService,
} from '../../../core/api';
import { DashboardStore } from '../../../core/dashboard/dashboard.store';
import { HasUnsavedChanges } from '../../../core/guards/unsaved-changes.guard';
import { NotificationService } from '../../../core/notifications/notification.service';
import { openConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { parseIsoDate } from '../../../shared/dates';
import { dailyTotals, dayLimit, halfHours } from '../hours.validators';
import { VACATION_LABEL } from '../timesheet-labels';
import { TimesheetStatusChip } from '../timesheet-status-chip';
import { mondayOf, shiftWeek, weekDays } from '../week';

type LineForm = FormGroup<{
  type: FormControl<EntryType>;
  projectId: FormControl<number | null>;
  activityId: FormControl<number | null>;
  hours: FormArray<FormControl<number | null>>;
}>;

interface LineOption {
  type: EntryType;
  id: number | null;
  label: string;
  detail?: string;
}

/**
 * The logged in employee's week (/timesheets/mine?week=2026-12-14): a grid whose rows are a
 * FormArray of lines (projects, activities, vacation) and whose columns are the 7 days, each line
 * being a FormArray of 7 cells. Totals per row, per day and per week are `computed` signals derived
 * from the form value, so they update while typing.
 */
@Component({
  selector: 'gep-my-timesheet',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    DatePipe,
    DecimalPipe,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatMenuModule,
    MatTooltipModule,
    TimesheetStatusChip,
  ],
  templateUrl: './my-timesheet.html',
  styleUrl: './my-timesheet.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MyTimesheet implements HasUnsavedChanges {
  private readonly api = inject(TimesheetsService);
  private readonly router = inject(Router);
  private readonly dialog = inject(MatDialog);
  private readonly notifications = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly dashboard = inject(DashboardStore);

  /** `?week=` query parameter (any day of the week); none: the current week. */
  readonly week = input<string>();

  protected readonly weekStart = computed(() => {
    const week = this.week();
    return mondayOf(week ? parseIsoDate(week) : new Date());
  });
  protected readonly days = computed(() => weekDays(this.weekStart()));
  protected readonly isCurrentWeek = computed(() => this.weekStart() === mondayOf(new Date()));

  protected readonly timesheet = rxResource({
    params: () => this.weekStart(),
    stream: ({ params: weekStart }) => this.api.getMyTimesheet({ weekStart }),
  });

  protected readonly history = rxResource({
    stream: () => this.api.listMyTimesheets({ size: 8 }),
  });

  private readonly assignmentsApi = inject(AssignmentsService);
  private readonly activitiesApi = inject(ActivitiesService);

  private readonly assignments = rxResource({
    stream: () => this.assignmentsApi.listMyAssignments(),
    defaultValue: [],
  });

  private readonly activities = rxResource({
    stream: () => this.activitiesApi.listActivities(),
    defaultValue: [],
  });

  protected readonly form = this.fb.group({
    lines: this.fb.array<LineForm>([], dayLimit),
  });

  protected get lines(): FormArray<LineForm> {
    return this.form.controls.lines;
  }

  /** The form value as a signal, so that `computed` can derive totals from it. */
  private readonly lineValues = toSignal(
    this.lines.valueChanges.pipe(
      startWith(null),
      map(() => this.lines.getRawValue()),
    ),
    { requireSync: true },
  );

  protected readonly dayTotals = computed(() => dailyTotals(this.lineValues()));
  protected readonly lineTotals = computed(() =>
    this.lineValues().map((line) =>
      line.hours.reduce<number>((sum, hours) => sum + (hours ?? 0), 0),
    ),
  );
  protected readonly weekTotal = computed(() =>
    this.dayTotals().reduce((sum, day) => sum + day, 0),
  );

  protected readonly editable = computed(() => this.timesheet.value()?.editable ?? false);

  /** Projects assigned to the employee during this week that are not in the grid yet. */
  protected readonly projectOptions = computed<LineOption[]>(() => {
    const [first, last] = [this.days()[0], this.days()[6]];
    const used = new Set(this.lineValues().map((line) => line.projectId));
    const options = this.assignments
      .value()
      .filter((a) => a.startDate <= last && (!a.endDate || a.endDate >= first))
      .filter((a) => !used.has(a.projectId))
      .map((a) => ({
        type: EntryType.PROJECT,
        id: a.projectId,
        label: a.projectCode,
        detail: a.projectName,
      }));
    return options.filter(
      (option, index) => options.findIndex((o) => o.id === option.id) === index,
    );
  });

  protected readonly activityOptions = computed<LineOption[]>(() => {
    const used = new Set(this.lineValues().map((line) => line.activityId));
    return this.activities
      .value()
      .filter((activity) => !used.has(activity.id))
      .map((activity) => ({ type: EntryType.ACTIVITY, id: activity.id, label: activity.name }));
  });

  protected readonly canAddVacation = computed(
    () => !this.lineValues().some((line) => line.type === EntryType.VACATION),
  );

  /** Row titles: from the loaded timesheet, the assignments and the activities catalog. */
  private readonly names = computed(() => {
    const names = new Map<string, { label: string; detail?: string }>();
    for (const assignment of this.assignments.value()) {
      names.set(`PROJECT:${assignment.projectId}`, {
        label: assignment.projectCode,
        detail: assignment.projectName,
      });
    }
    for (const activity of this.activities.value()) {
      names.set(`ACTIVITY:${activity.id}`, { label: activity.name });
    }
    for (const line of this.timesheet.value()?.lines ?? []) {
      if (line.projectCode) {
        names.set(`PROJECT:${line.projectId}`, {
          label: line.projectCode,
          detail: line.projectName ?? undefined,
        });
      }
      if (line.activityName) {
        names.set(`ACTIVITY:${line.activityId}`, { label: line.activityName });
      }
    }
    return names;
  });

  protected readonly saving = signal(false);

  constructor() {
    // Each loaded (or saved) timesheet rebuilds the grid
    effect(() => {
      const timesheet = this.timesheet.value();
      if (timesheet) {
        this.load(timesheet);
      }
    });
  }

  hasUnsavedChanges(): boolean {
    return this.form.dirty && !this.saving();
  }

  protected lineName(index: number): { label: string; detail?: string } {
    const line = this.lineValues()[index];
    if (!line || line.type === EntryType.VACATION) {
      return { label: VACATION_LABEL };
    }
    const id = line.type === EntryType.PROJECT ? line.projectId : line.activityId;
    return this.names().get(`${line.type}:${id}`) ?? { label: '…' };
  }

  protected goToWeek(weeks: number): void {
    void this.router.navigate([], { queryParams: { week: shiftWeek(this.weekStart(), weeks) } });
  }

  protected goToCurrentWeek(): void {
    void this.router.navigate([], { queryParams: {} });
  }

  protected addLine(option: LineOption | null): void {
    const type = option?.type ?? EntryType.VACATION;
    this.lines.push(
      this.lineForm({
        type,
        projectId: type === EntryType.PROJECT ? option!.id : null,
        activityId: type === EntryType.ACTIVITY ? option!.id : null,
        hours: Array<number | null>(7).fill(null),
      }),
    );
    this.lines.markAsDirty();
  }

  protected removeLine(index: number): void {
    this.lines.removeAt(index);
    this.lines.markAsDirty();
  }

  protected save(): void {
    this.persist().subscribe({
      next: () => this.notifications.success($localize`:@@timesheets.saved:Week saved.`),
      error: () => undefined, // already shown by the error interceptor
    });
  }

  /** Saves pending changes first, then submits with the version the save returned. */
  protected submit(): void {
    this.persist()
      .pipe(
        switchMap((saved) =>
          this.api.submitMyTimesheet({
            weekStart: saved.weekStart,
            versionRequest: { version: saved.version! },
          }),
        ),
      )
      .subscribe({
        next: (submitted) => {
          this.timesheet.set(submitted);
          this.history.reload();
          this.dashboard.refresh();
          this.notifications.success($localize`:@@timesheets.submitted:Week sent for approval.`);
        },
        error: () => undefined, // already shown by the error interceptor
      });
  }

  protected discard(): void {
    openConfirmDialog(this.dialog, {
      title: $localize`:@@timesheets.discardTitle:Discard this week?`,
      message: $localize`:@@timesheets.discardMessage:All the hours of this week will be deleted.`,
      confirmLabel: $localize`:@@timesheets.discard:Discard week`,
    })
      .pipe(
        filter(Boolean),
        switchMap(() => this.api.discardMyTimesheet({ weekStart: this.weekStart() })),
      )
      .subscribe(() => {
        this.form.markAsPristine();
        this.timesheet.reload();
        this.history.reload();
        this.dashboard.refresh();
      });
  }

  /** PUT of the whole grid when there are changes (or the week was never saved). */
  private persist(): Observable<TimesheetResponse> {
    const current = this.timesheet.value()!;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return EMPTY;
    }
    if (!this.form.dirty && current.id !== null) {
      return of(current);
    }
    this.saving.set(true);
    return this.api
      .saveMyTimesheet({
        weekStart: this.weekStart(),
        timesheetRequest: { lines: this.toRequest(), version: current.version ?? undefined },
      })
      .pipe(
        tap((saved) => {
          this.timesheet.set(saved);
          this.history.reload();
          this.dashboard.refresh();
        }),
        // Success or error (the error interceptor shows the message and the grid keeps the changes)
        finalize(() => this.saving.set(false)),
      );
  }

  private load(timesheet: TimesheetResponse): void {
    const days = weekDays(timesheet.weekStart);
    this.lines.clear({ emitEvent: false });
    for (const line of timesheet.lines) {
      const hours = days.map(
        (day) => line.entries.find((entry) => entry.date === day)?.hours ?? null,
      );
      this.lines.push(
        this.lineForm({
          type: line.type,
          projectId: line.projectId,
          activityId: line.activityId,
          hours,
        }),
        { emitEvent: false },
      );
    }
    this.lines.updateValueAndValidity(); // recalculates the totals (valueChanges)
    this.form.markAsPristine();
    if (timesheet.editable) {
      this.form.enable({ emitEvent: false });
    } else {
      this.form.disable({ emitEvent: false });
    }
  }

  private lineForm(value: {
    type: EntryType;
    projectId: number | null;
    activityId: number | null;
    hours: (number | null)[];
  }): LineForm {
    return this.fb.group({
      type: this.fb.control(value.type),
      projectId: this.fb.control<number | null>(value.projectId),
      activityId: this.fb.control<number | null>(value.activityId),
      hours: this.fb.array(
        value.hours.map((hours) => this.fb.control<number | null>(hours, halfHours)),
      ),
    });
  }

  private toRequest(): TimesheetLineRequest[] {
    const days = this.days();
    return this.lines.getRawValue().map((line) => ({
      type: line.type,
      projectId: line.projectId ?? undefined,
      activityId: line.activityId ?? undefined,
      entries: line.hours.flatMap((hours, day) => (hours ? [{ date: days[day], hours }] : [])),
    }));
  }
}
