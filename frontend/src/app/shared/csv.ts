/** A CSV column: header and how to get the value of a row. */
export interface CsvColumn<T> {
  header: string;
  value: (row: T) => string | number | null | undefined;
}

/**
 * Builds a CSV document (RFC 4180): fields with separators, quotes or line breaks are quoted, and
 * quotes are doubled. Numbers are written with a dot, so spreadsheets read them as numbers.
 */
export function toCsv<T>(rows: readonly T[], columns: readonly CsvColumn<T>[]): string {
  const line = (values: (string | number | null | undefined)[]) =>
    values.map((value) => escape(value)).join(',');
  return [
    line(columns.map((column) => column.header)),
    ...rows.map((row) => line(columns.map((column) => column.value(row)))),
  ].join('\r\n');
}

/** Saves a CSV in the browser. The BOM makes Excel read accents (UTF-8) correctly. */
export function downloadCsv(fileName: string, csv: string): void {
  const url = URL.createObjectURL(new Blob(['\uFEFF', csv], { type: 'text/csv;charset=utf-8' }));
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName;
  link.click();
  URL.revokeObjectURL(url);
}

function escape(value: string | number | null | undefined): string {
  if (value === null || value === undefined) {
    return '';
  }
  const text = String(value);
  return /[",\r\n]/.test(text) ? `"${text.replace(/"/g, '""')}"` : text;
}
