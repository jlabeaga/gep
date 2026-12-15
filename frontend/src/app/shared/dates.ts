/**
 * The API exchanges dates as 'yyyy-MM-dd'. Use the local date parts: `toISOString()` converts to
 * UTC and could return the previous day.
 */
export function toIsoDate(date: Date): string {
  const pad = (value: number) => String(value).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

/** 'yyyy-MM-dd' → local midnight. `new Date('2024-01-15')` would be UTC midnight instead. */
export function parseIsoDate(value: string): Date {
  const [year, month, day] = value.split('-').map(Number);
  return new Date(year, month - 1, day);
}

/** Nullable variants for optional dates (open-ended projects, assignments...). */
export function toIsoDateOrUndefined(date: Date | null): string | undefined {
  return date ? toIsoDate(date) : undefined;
}

export function parseIsoDateOrNull(value: string | null | undefined): Date | null {
  return value ? parseIsoDate(value) : null;
}
