import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

const FORMAT = /^[ABCDEFGHJKLMNPQRSUVW]\d{7}[0-9A-J]$/;
const CONTROL_LETTERS = 'JABCDEFGHI';

/** Removes spaces and dashes and upper-cases, as the backend TaxId value object does. */
export function normalizeTaxId(value: string): string {
  return value.replace(/[\s-]/g, '').toUpperCase();
}

/**
 * Spanish company tax id (CIF). Mirrors the backend `TaxId` value object, so most mistakes are
 * reported while typing; the backend still validates, because the client can always be bypassed.
 */
export function isValidCif(raw: string): boolean {
  const cif = normalizeTaxId(raw);
  if (!FORMAT.test(cif)) {
    return false;
  }
  let sum = 0;
  for (let i = 0; i < 7; i++) {
    const digit = Number(cif[i + 1]);
    if (i % 2 === 0) {
      const doubled = digit * 2;
      sum += Math.floor(doubled / 10) + (doubled % 10);
    } else {
      sum += digit;
    }
  }
  const expected = (10 - (sum % 10)) % 10;
  const expectedLetter = CONTROL_LETTERS[expected];
  const expectedDigit = String(expected);
  const type = cif[0];
  const control = cif[8];

  if ('KPQS'.includes(type)) {
    return control === expectedLetter;
  }
  if ('ABEH'.includes(type)) {
    return control === expectedDigit;
  }
  return control === expectedLetter || control === expectedDigit;
}

/** `{ cif: true }` when the value is not a valid CIF. Empty values are left to `required`. */
export const cifValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const value = control.value as string | null;
  return !value || isValidCif(value) ? null : { cif: true };
};
