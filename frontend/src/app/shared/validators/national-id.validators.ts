import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

const FORMAT = /^[XYZ\d]\d{7}[A-Z]$/;
const LETTERS = 'TRWAGMYFPDXBNJZSQVHLCKE';
const NIE_PREFIX: Record<string, string> = { X: '0', Y: '1', Z: '2' };

export function normalizeNationalId(value: string): string {
  return value.replace(/[\s-]/g, '').toUpperCase();
}

/**
 * Spanish DNI (12345678Z) or NIE (X1234567L): the letter is `LETTERS[number % 23]`.
 * Mirrors the backend `NationalId` value object.
 */
export function isValidNationalId(raw: string): boolean {
  const id = normalizeNationalId(raw);
  if (!FORMAT.test(id)) {
    return false;
  }
  const digits = (NIE_PREFIX[id[0]] ?? id[0]) + id.slice(1, 8);
  return id[8] === LETTERS[Number(digits) % 23];
}

/** `{ nationalId: true }` when the value is not a valid DNI/NIE. Empty values are left to `required`. */
export const nationalIdValidator: ValidatorFn = (
  control: AbstractControl,
): ValidationErrors | null => {
  const value = control.value as string | null;
  return !value || isValidNationalId(value) ? null : { nationalId: true };
};
