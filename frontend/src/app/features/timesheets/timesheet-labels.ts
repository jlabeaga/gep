import { TimesheetStatus } from '../../core/api';

export const TIMESHEET_STATUS_LABELS: Record<TimesheetStatus, string> = {
  DRAFT: $localize`:@@timesheetStatus.DRAFT:Draft`,
  SUBMITTED: $localize`:@@timesheetStatus.SUBMITTED:Submitted`,
  APPROVED: $localize`:@@timesheetStatus.APPROVED:Approved`,
  REJECTED: $localize`:@@timesheetStatus.REJECTED:Rejected`,
  INVOICED: $localize`:@@timesheetStatus.INVOICED:Invoiced`,
};

export const TIMESHEET_STATUSES = Object.keys(TIMESHEET_STATUS_LABELS) as TimesheetStatus[];

export const VACATION_LABEL = $localize`:@@timesheets.vacation:Vacation`;
