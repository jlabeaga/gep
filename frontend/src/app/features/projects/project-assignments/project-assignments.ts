import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, input, numberAttribute } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import {
  FormGroupDirective,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { provideNativeDateAdapter } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink } from '@angular/router';
import { filter, switchMap } from 'rxjs';
import {
  AssignmentResponse,
  AssignmentsService,
  JobRole,
  ProjectsService,
} from '../../../core/api';
import { NotificationService } from '../../../core/notifications/notification.service';
import { EntityAutocomplete } from '../../../shared/autocomplete/entity-autocomplete';
import { openConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { toIsoDate, toIsoDateOrUndefined } from '../../../shared/dates';
import { EmployeeLookup } from '../../employees/employee-lookup';
import { JOB_ROLE_LABELS } from '../../employees/job-roles';
import { dateRange } from '../project-form/rates.validators';

/** Employees assigned to a project (/projects/:id/assignments), managed by managers. */
@Component({
  selector: 'gep-project-assignments',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    DatePipe,
    MatCardModule,
    MatTableModule,
    MatFormFieldModule,
    MatInputModule,
    MatDatepickerModule,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
    EntityAutocomplete,
  ],
  providers: [provideNativeDateAdapter()],
  templateUrl: './project-assignments.html',
  styleUrl: './project-assignments.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProjectAssignments {
  private readonly projectsApi = inject(ProjectsService);
  private readonly api = inject(AssignmentsService);
  private readonly dialog = inject(MatDialog);
  private readonly notifications = inject(NotificationService);
  protected readonly employeeLookup = inject(EmployeeLookup);

  /** Route parameter; always present on this route. */
  readonly id = input.required({ transform: numberAttribute });

  protected readonly project = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.projectsApi.getProject({ id }),
  });

  protected readonly assignments = rxResource({
    params: () => this.id(),
    stream: ({ params: projectId }) => this.api.listProjectAssignments({ projectId }),
    defaultValue: [],
  });

  protected readonly form = inject(NonNullableFormBuilder).group(
    {
      // The autocomplete is a ControlValueAccessor: for the form it's a plain number control
      employeeId: [null as number | null, Validators.required],
      startDate: [null as Date | null, Validators.required],
      endDate: [null as Date | null],
    },
    { validators: dateRange('startDate', 'endDate') },
  );

  protected readonly columns = ['employee', 'jobRole', 'startDate', 'endDate', 'actions'];

  protected jobRoleLabel(role: JobRole): string {
    return JOB_ROLE_LABELS[role];
  }

  protected assign(formDirective: FormGroupDirective): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { employeeId, startDate, endDate } = this.form.getRawValue();
    this.api
      .assignEmployee({
        projectId: this.id(),
        assignmentRequest: {
          employeeId: employeeId!,
          startDate: toIsoDate(startDate!),
          endDate: toIsoDateOrUndefined(endDate),
        },
      })
      .subscribe({
        next: (assignment) => {
          formDirective.resetForm();
          this.notifications.success(
            $localize`:@@assignments.assigned:${assignment.employeeName}:NAME: has been assigned.`,
          );
          this.assignments.reload();
        },
        // The error interceptor already shows the message (overlapping period...); keep the form
        error: () => undefined,
      });
  }

  protected unassign(assignment: AssignmentResponse): void {
    openConfirmDialog(this.dialog, {
      title: $localize`:@@assignments.unassignTitle:Remove assignment?`,
      message: $localize`:@@assignments.unassignMessage:${assignment.employeeName}:NAME: will no longer be able to log hours to this project.`,
      confirmLabel: $localize`:@@common.delete:Delete`,
    })
      .pipe(
        filter(Boolean),
        switchMap(() =>
          this.api.unassignEmployee({ projectId: this.id(), assignmentId: assignment.id }),
        ),
      )
      .subscribe(() => this.assignments.reload());
  }
}
