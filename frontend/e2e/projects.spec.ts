import { expect, test } from '@playwright/test';
import { USERS, login } from './support/session';

test.describe('Projects', () => {
  test('a manager filters projects by text and by "open today"', async ({ page }) => {
    await login(page, USERS.manager);
    await page.getByRole('link', { name: 'Projects' }).click();

    await page.getByLabel('Search by code or name').fill('billing');
    // TELCO-BSS ended in 2025: hidden while "Only open today" is on
    await expect(page.getByText('No project matches the search.')).toBeVisible();

    await page.getByText('Only open today').click();
    await expect(page.getByRole('row', { name: /TELCO-BSS/ })).toBeVisible();
    // Managers can browse but not edit
    await expect(page.getByRole('link', { name: 'Edit' })).toHaveCount(0);
  });

  test('an administrator edits the rate table (and restores it)', async ({ page }) => {
    await login(page, USERS.admin);
    await page.goto('./projects');
    await page.getByLabel('Search by code or name').fill('smart meter');
    await page
      .getByRole('row', { name: /ENERGY-IOT/ })
      .getByRole('link', { name: 'Edit' })
      .click();

    const rows = page.getByTestId('rate-row');
    await expect(rows).toHaveCount(6); // ENERGY-IOT has no QA rates
    await page.getByRole('button', { name: 'Add rate' }).click();
    await rows.nth(6).getByRole('combobox', { name: 'Job role' }).click();
    await page.getByRole('option', { name: 'Senior developer' }).click();
    await expect(page.getByText('Each job role can only have one rate.')).toBeVisible();
    await expect(page.getByRole('listbox')).toHaveCount(0); // wait for the panel to close

    await rows.nth(6).getByRole('combobox', { name: 'Job role' }).click();
    await page.getByRole('option', { name: 'Senior QA' }).click();
    await rows.nth(6).getByRole('spinbutton', { name: 'Rate' }).fill('55');
    await page.getByRole('button', { name: 'Save' }).click();
    await expect(page).toHaveURL(/\/projects$/);

    await page.getByLabel('Search by code or name').fill('smart meter');
    await expect(page.getByRole('row', { name: /ENERGY-IOT/ })).toContainText('7');

    // Restore the seed data: remove the QA rate again
    await page
      .getByRole('row', { name: /ENERGY-IOT/ })
      .getByRole('link', { name: 'Edit' })
      .click();
    await rows.nth(6).getByRole('button', { name: 'Remove rate' }).click();
    await page.getByRole('button', { name: 'Save' }).click();
    await expect(page).toHaveURL(/\/projects$/);
  });

  test('a manager assigns an employee with the autocomplete (and removes it)', async ({ page }) => {
    await login(page, USERS.manager);
    await page.goto('./projects');
    await page.getByLabel('Search by code or name').fill('smart meter');
    await page
      .getByRole('row', { name: /ENERGY-IOT/ })
      .getByRole('link', { name: 'Assignments' })
      .click();
    await expect(page.getByRole('heading', { name: /ENERGY-IOT/ })).toBeVisible();

    await page.getByLabel('Employee').fill('javier');
    await page.getByRole('option', { name: /Javier Martín/ }).click();
    await page.getByLabel('Start').fill('1/1/2030');
    await page.getByRole('button', { name: 'Assign' }).click();

    const row = page.getByRole('row', { name: /Javier Martín/ });
    await expect(row).toBeVisible();

    // The same period again overlaps: the API refuses and the message is shown
    await page.getByLabel('Employee').fill('javier');
    await page.getByRole('option', { name: /Javier Martín/ }).click();
    await page.getByLabel('Start').fill('6/1/2030');
    await page.getByRole('button', { name: 'Assign' }).click();
    await expect(
      page.getByText('The employee is already assigned to the project in that period.'),
    ).toBeVisible();

    await row.getByRole('button', { name: 'Delete' }).click();
    await page.getByRole('dialog').getByRole('button', { name: 'Delete' }).click();
    await expect(row).toHaveCount(0);
  });
});
