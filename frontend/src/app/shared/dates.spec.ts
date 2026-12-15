import { describe, expect, it } from 'vitest';
import { parseIsoDate, parseIsoDateOrNull, toIsoDate, toIsoDateOrUndefined } from './dates';

describe('dates', () => {
  it('converts dates without time zone shifts', () => {
    expect(toIsoDate(new Date(2026, 11, 31, 23, 30))).toBe('2026-12-31');
    expect(parseIsoDate('2026-01-01')).toEqual(new Date(2026, 0, 1));
  });

  it('handles optional dates', () => {
    expect(toIsoDateOrUndefined(null)).toBeUndefined();
    expect(parseIsoDateOrNull(null)).toBeNull();
    expect(parseIsoDateOrNull('2026-02-03')).toEqual(new Date(2026, 1, 3));
  });
});
