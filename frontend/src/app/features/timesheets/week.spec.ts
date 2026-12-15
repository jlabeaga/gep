import { mondayOf, shiftWeek, weekDays } from './week';

describe('week', () => {
  it('finds the Monday of any day of the week', () => {
    expect(mondayOf(new Date(2026, 11, 14))).toBe('2026-12-14'); // Monday
    expect(mondayOf(new Date(2026, 11, 20))).toBe('2026-12-14'); // Sunday
    expect(mondayOf(new Date(2027, 0, 1))).toBe('2026-12-28'); // across years
  });

  it('moves whole weeks', () => {
    expect(shiftWeek('2026-12-28', 1)).toBe('2027-01-04');
    expect(shiftWeek('2026-03-30', -1)).toBe('2026-03-23'); // across a DST change
  });

  it('lists the seven days from Monday', () => {
    expect(weekDays('2026-12-28')).toEqual([
      '2026-12-28',
      '2026-12-29',
      '2026-12-30',
      '2026-12-31',
      '2027-01-01',
      '2027-01-02',
      '2027-01-03',
    ]);
  });
});
