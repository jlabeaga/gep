import { FormControl } from '@angular/forms';
import { describe, expect, it } from 'vitest';
import { isValidNationalId, nationalIdValidator } from './national-id.validators';

describe('national id validators', () => {
  it.each(['12345678Z', '00000000T', 'X1234567L', 'Y1234567X', 'z-1234567r'])(
    'accepts %s',
    (value) => expect(isValidNationalId(value)).toBe(true),
  );

  it.each(['12345678A', '1234567Z', 'A1234567L', 'X1234567A', 'B83204172'])('rejects %s', (value) =>
    expect(isValidNationalId(value)).toBe(false),
  );

  it('works as a form validator', () => {
    expect(nationalIdValidator(new FormControl(''))).toBeNull();
    expect(nationalIdValidator(new FormControl('12345678A'))).toEqual({ nationalId: true });
  });
});
