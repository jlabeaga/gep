import { HttpErrorResponse } from '@angular/common/http';

/** Body of every backend error: RFC 9457 ProblemDetail plus a stable `code`. */
export interface ApiProblem {
  status: number;
  detail?: string;
  code?: string;
  errors?: { field: string; code: string; message: string }[];
}

/**
 * Backend error codes translated in the frontend. The backend never sends user-facing text,
 * so adding a language only means translating these messages (see docs/adr/0003-build-time-i18n.md).
 * Features add their own codes here as they appear.
 */
const MESSAGES: Record<string, string> = {
  INVALID_CREDENTIALS: $localize`:@@error.INVALID_CREDENTIALS:Invalid email or password.`,
  UNAUTHENTICATED: $localize`:@@error.UNAUTHENTICATED:You need to log in.`,
  ACCESS_DENIED: $localize`:@@error.ACCESS_DENIED:You are not allowed to perform this operation.`,
  VALIDATION_FAILED: $localize`:@@error.VALIDATION_FAILED:Some fields are not valid.`,
  CONCURRENT_MODIFICATION: $localize`:@@error.CONCURRENT_MODIFICATION:Someone else modified this data. Reload and try again.`,
  CURRENT_PASSWORD_INVALID: $localize`:@@error.CURRENT_PASSWORD_INVALID:The current password is not correct.`,
  INVALID_ARGUMENT: $localize`:@@error.INVALID_ARGUMENT:Some data is not valid.`,
  DATA_CONFLICT: $localize`:@@error.DATA_CONFLICT:The operation conflicts with existing data. Reload and try again.`,
  RESOURCE_IN_USE: $localize`:@@error.RESOURCE_IN_USE:It cannot be deleted because other data uses it.`,
  CODE_DUPLICATED: $localize`:@@error.CODE_DUPLICATED:This code is already used.`,
  CLIENT_TAX_ID_DUPLICATED: $localize`:@@error.CLIENT_TAX_ID_DUPLICATED:Another client has this tax id.`,
  EMPLOYEE_EMAIL_DUPLICATED: $localize`:@@error.EMPLOYEE_EMAIL_DUPLICATED:Another employee has this email.`,
  EMPLOYEE_NATIONAL_ID_DUPLICATED: $localize`:@@error.EMPLOYEE_NATIONAL_ID_DUPLICATED:Another employee has this national id.`,
  PROJECT_CODE_DUPLICATED: $localize`:@@error.PROJECT_CODE_DUPLICATED:Another project has this code.`,
  EMPLOYEE_INACTIVE: $localize`:@@error.EMPLOYEE_INACTIVE:Inactive employees cannot be assigned to projects.`,
  ASSIGNMENT_OUTSIDE_PROJECT_PERIOD: $localize`:@@error.ASSIGNMENT_OUTSIDE_PROJECT_PERIOD:The assignment must be inside the project period.`,
  ASSIGNMENT_OVERLAPS: $localize`:@@error.ASSIGNMENT_OVERLAPS:The employee is already assigned to the project in that period.`,
  TIMESHEET_NOT_EDITABLE: $localize`:@@error.TIMESHEET_NOT_EDITABLE:This timesheet can no longer be changed.`,
  TIMESHEET_INVALID_TRANSITION: $localize`:@@error.TIMESHEET_INVALID_TRANSITION:The timesheet is not in a status that allows this action.`,
  TIMESHEET_EMPTY: $localize`:@@error.TIMESHEET_EMPTY:An empty week cannot be submitted.`,
  TIMESHEET_DAY_LIMIT_EXCEEDED: $localize`:@@error.TIMESHEET_DAY_LIMIT_EXCEEDED:A day cannot have more than 12 hours.`,
  TIMESHEET_DUPLICATED_LINE: $localize`:@@error.TIMESHEET_DUPLICATED_LINE:The same project or activity appears twice.`,
  TIMESHEET_RATE_MISSING: $localize`:@@error.TIMESHEET_RATE_MISSING:A project of this timesheet has no hourly rate for the employee's job role. Add it to the project first.`,
  TIMESHEET_PROJECT_NOT_ASSIGNED: $localize`:@@error.TIMESHEET_PROJECT_NOT_ASSIGNED:There are hours in a project you are not assigned to on that day.`,
  PASSWORD_TOO_WEAK: $localize`:@@error.PASSWORD_TOO_WEAK:The password needs at least 8 characters, with letters and digits.`,
};

export function problemOf(error: HttpErrorResponse): ApiProblem | null {
  const body: unknown = error.error;
  return body && typeof body === 'object' && 'status' in body ? (body as ApiProblem) : null;
}

/** User-facing, translated message for an HTTP error. */
export function errorMessage(error: HttpErrorResponse): string {
  const code = problemOf(error)?.code;
  if (code && MESSAGES[code]) {
    return MESSAGES[code];
  }
  if (error.status === 0) {
    return $localize`:@@error.network:The server cannot be reached. Check your connection.`;
  }
  if (error.status === 404) {
    return $localize`:@@error.notFound:The requested data does not exist.`;
  }
  if (error.status === 403) {
    return MESSAGES['ACCESS_DENIED'];
  }
  return $localize`:@@error.unexpected:Unexpected error. Please try again later.`;
}
