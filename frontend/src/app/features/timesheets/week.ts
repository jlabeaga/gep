import { parseIsoDate, toIsoDate } from '../../shared/dates';

/** Monday of the week of `date`, as 'yyyy-MM-dd' (timesheet weeks go from Monday to Sunday). */
export function mondayOf(date: Date): string {
  const daysSinceMonday = (date.getDay() + 6) % 7; // getDay(): Sunday = 0
  return toIsoDate(addDays(date, -daysSinceMonday));
}

/** Monday of the week `weeks` weeks before (negative) or after `weekStart`. */
export function shiftWeek(weekStart: string, weeks: number): string {
  return toIsoDate(addDays(parseIsoDate(weekStart), weeks * 7));
}

/** The seven days of the week, Monday first, as 'yyyy-MM-dd'. */
export function weekDays(weekStart: string): string[] {
  const monday = parseIsoDate(weekStart);
  return Array.from({ length: 7 }, (_, index) => toIsoDate(addDays(monday, index)));
}

function addDays(date: Date, days: number): Date {
  return new Date(date.getFullYear(), date.getMonth(), date.getDate() + days);
}
