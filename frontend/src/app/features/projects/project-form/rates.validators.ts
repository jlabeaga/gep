import { AbstractControl, FormArray, ValidationErrors, ValidatorFn } from '@angular/forms';

/**
 * FormArray validator: each job role may appear only once. Validators on a FormArray see all its
 * rows at once, which is what cross-row rules need.
 */
export const uniqueJobRoles: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const roles = (control as FormArray).controls
    .map((row) => row.get('jobRole')?.value as string | null)
    .filter((role): role is string => !!role);
  const duplicated = roles.filter((role, index) => roles.indexOf(role) !== index);
  return duplicated.length ? { duplicatedJobRoles: [...new Set(duplicated)] } : null;
};

/** Group validator: the end date, when present, can't be before the start date. */
export function dateRange(startKey: string, endKey: string): ValidatorFn {
  return (group: AbstractControl): ValidationErrors | null => {
    const start = group.get(startKey)?.value as Date | null;
    const end = group.get(endKey)?.value as Date | null;
    return start && end && end < start ? { dateRange: true } : null;
  };
}
