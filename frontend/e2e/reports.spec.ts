import { expect, test } from '@playwright/test';
import { USERS, login, menuLink } from './support/session';

test.describe('Reports', () => {
  test.beforeEach(async ({ page }) => {
    await login(page, USERS.manager);
    await menuLink(page, 'Reports').click();
    // The sample timesheets go from September to December 2026
    await page.getByPlaceholder('Start').fill('9/1/2026');
    await page.getByPlaceholder('End').fill('12/31/2026');
    await page.getByPlaceholder('End').blur();
  });

  test('hours by project and by department, exported as CSV', async ({ page }) => {
    const table = page.getByTestId('hours-table');
    await expect(table.getByRole('row', { name: /BANK-CORE/ })).toBeVisible();

    await page.getByText('Department', { exact: true }).click();
    await expect(table.getByRole('row', { name: /Software Development/ })).toBeVisible();
    await expect(table.getByRole('columnheader', { name: 'Vacation' })).toBeVisible();

    const download = page.waitForEvent('download');
    await page.getByRole('button', { name: 'Export CSV' }).click();
    expect((await download).suggestedFilename()).toBe(
      'hours-by-department-2026-09-01-2026-12-31.csv',
    );
  });

  test('profitability per project', async ({ page }) => {
    await page.getByRole('tab', { name: 'Profitability' }).click();

    const table = page.getByTestId('profitability-table');
    await expect(table.getByRole('row', { name: /HEALTH-EHR/ })).toBeVisible();
    await expect(page.getByTestId('margin-total')).toHaveText(/\d%/);
  });

  test('the dashboard shows the company counters', async ({ page }) => {
    await menuLink(page, 'Home').click();
    await expect(page.getByTestId('pending-approval')).toContainText('timesheets pending approval');
    await expect(page.getByTestId('badge-pendingApproval')).toBeVisible();
  });
});
