import { toCsv } from './csv';

describe('toCsv', () => {
  it('writes a header and one line per row, quoting when needed', () => {
    const rows = [
      { name: 'Smith, John', hours: 7.5 },
      { name: 'Say "hi"', hours: null },
    ];

    const csv = toCsv(rows, [
      { header: 'Name', value: (row) => row.name },
      { header: 'Hours', value: (row) => row.hours },
    ]);

    expect(csv).toBe('Name,Hours\r\n"Smith, John",7.5\r\n"Say ""hi""",');
  });
});
