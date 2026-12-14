import { AbstractControl, FormArray, ValidationErrors, ValidatorFn } from '@angular/forms';

export const MAX_HOURS_PER_DAY = 12;

/** A cell: empty, or between 0 and 12 in steps of half an hour. */
export const halfHours: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const value = control.value as number | null;
  if (value === null || value === undefined) {
    return null;
  }
  const valid = value >= 0 && value <= MAX_HOURS_PER_DAY && Number.isInteger(value * 2);
  return valid ? null : { halfHours: true };
};

/**
 * On the array of lines: no day may add up to more than 12 hours. The error lists the indexes
 * (0 = Monday) of the days over the limit, so the grid can highlight them.
 */
export const dayLimit: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const totals = dailyTotals(
    (control as FormArray).getRawValue() as { hours: (number | null)[] }[],
  );
  const days = totals.flatMap((total, day) => (total > MAX_HOURS_PER_DAY ? [day] : []));
  return days.length ? { dayLimit: days } : null;
};

/** Sum of each day (7 values) of the given lines. */
export function dailyTotals(lines: { hours: (number | null)[] }[]): number[] {
  return Array.from({ length: 7 }, (_, day) =>
    lines.reduce((sum, line) => sum + (line.hours[day] ?? 0), 0),
  );
}
