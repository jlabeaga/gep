import { Injectable, inject } from '@angular/core';
import { map } from 'rxjs';
import { EmployeesService } from '../../core/api';
import { EntityLookup, EntityOption } from '../../shared/autocomplete/entity-autocomplete';
import { JOB_ROLE_LABELS } from './job-roles';

/** Active employees for the reusable autocomplete. */
@Injectable({ providedIn: 'root' })
export class EmployeeLookup implements EntityLookup {
  private readonly api = inject(EmployeesService);

  search(text: string) {
    return this.api
      .searchEmployees({ search: text, active: true, size: 10 })
      .pipe(map((page) => page.content.map(toOption)));
  }

  resolve(id: number) {
    return this.api.getEmployee({ id }).pipe(map(toOption));
  }
}

function toOption(employee: {
  id: number;
  fullName: string;
  jobRole: keyof typeof JOB_ROLE_LABELS;
}): EntityOption {
  return { id: employee.id, label: employee.fullName, detail: JOB_ROLE_LABELS[employee.jobRole] };
}
