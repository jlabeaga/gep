import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/**
 * Synchronous validators are plain functions: they receive the control and return either `null`
 * (valid) or an object describing the errors, e.g. `{ passwordStrength: true }`.
 */

/** Mirrors the backend PasswordPolicy: at least 8 characters, letters and digits. */
export const passwordStrength: ValidatorFn = (
  control: AbstractControl,
): ValidationErrors | null => {
  const value = control.value as string | null;
  if (!value) {
    return null; // emptiness is Validators.required's job
  }
  const strong = value.length >= 8 && /[A-Za-z]/.test(value) && /\d/.test(value);
  return strong ? null : { passwordStrength: true };
};

/**
 * Cross-field validator, applied to a FormGroup: checks that two of its controls are equal.
 * The error is set on the group (`group.hasError('fieldsMismatch')`).
 */
export function fieldsMatch(field: string, confirmation: string): ValidatorFn {
  return (group: AbstractControl): ValidationErrors | null => {
    const value = group.get(field)?.value as unknown;
    const confirmed = group.get(confirmation)?.value as unknown;
    return value && confirmed && value !== confirmed ? { fieldsMismatch: true } : null;
  };
}
