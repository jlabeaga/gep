import { FormControl } from '@angular/forms';
import { describe, expect, it } from 'vitest';
import { cifValidator, isValidCif, normalizeTaxId } from './tax-id.validators';

describe('tax id validators', () => {
  it.each(['A58102344', 'B83204172', 'Q2826004J', 'G12345674', 'G1234567D', 'b-8320417 2'])(
    'accepts the valid CIF %s',
    (value) => expect(isValidCif(value)).toBe(true),
  );

  it.each(['A58102345', 'A5810234D', 'Q28260040', 'I12345674', '12345678Z', 'B8320417'])(
    'rejects the invalid CIF %s',
    (value) => expect(isValidCif(value)).toBe(false),
  );

  it('normalizes like the backend', () => {
    expect(normalizeTaxId(' b-83204172 ')).toBe('B83204172');
  });

  it('leaves empty values to the required validator', () => {
    expect(cifValidator(new FormControl(''))).toBeNull();
    expect(cifValidator(new FormControl('A58102345'))).toEqual({ cif: true });
  });
});
