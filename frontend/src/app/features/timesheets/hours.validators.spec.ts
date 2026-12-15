import { FormArray, FormControl, FormGroup } from '@angular/forms';
import { dailyTotals, dayLimit, halfHours } from './hours.validators';

describe('hours validators', () => {
  it.each([null, 0, 0.5, 8, 12])('accepts %s hours in a cell', (value) => {
    expect(halfHours(new FormControl(value))).toBeNull();
  });

  it.each([-1, 7.25, 12.5])('rejects %s hours in a cell', (value) => {
    expect(halfHours(new FormControl(value))).toEqual({ halfHours: true });
  });

  it('flags the days that add up to more than 12 hours across lines', () => {
    const line = (hours: (number | null)[]) =>
      new FormGroup({ hours: new FormArray(hours.map((value) => new FormControl(value))) });
    const lines = new FormArray([
      line([8, 8, 8, null, null, null, null]),
      line([4, 4.5, null, null, null, null, null]),
    ]);

    expect(dayLimit(lines)).toEqual({ dayLimit: [1] });
  });

  it('adds up each day', () => {
    expect(
      dailyTotals([{ hours: [1, null, 2, 0, 0, 0, 0] }, { hours: [1, 1, 0, 0, 0, 0, 0] }]),
    ).toEqual([2, 1, 2, 0, 0, 0, 0]);
  });
});
