import { Page, expect, test } from '@playwright/test';
import { USERS, login, switchUser } from './support/session';

/**
 * A random Monday years ahead: never touches the sample data, and a run interrupted halfway does not
 * break the next one. The happy path discards the week at the end.
 */
function randomFutureMonday(): { iso: string; label: string } {
  const monday = new Date(2031, 0, 6 + 7 * Math.floor(Math.random() * 500));
  const pad = (value: number) => String(value).padStart(2, '0');
  return {
    iso: `${monday.getFullYear()}-${pad(monday.getMonth() + 1)}-${pad(monday.getDate())}`,
    label: monday.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' }),
  };
}

async function addLine(page: Page, name: RegExp): Promise<void> {
  await page.getByRole('button', { name: 'Add line' }).click();
  await page.getByRole('menuitem', { name }).click();
}

test.describe('Timesheets', () => {
  test('a week goes from the employee to the manager and back', async ({ page }) => {
    const week = randomFutureMonday();

    // The employee logs hours and submits the week
    await login(page, USERS.employee);
    await page.goto(`./timesheets/mine?week=${week.iso}`);
    await addLine(page, /BANK-CORE/);
    const line = page.getByTestId('timesheet-line');
    await line.getByRole('spinbutton').nth(0).fill('8');
    await line.getByRole('spinbutton').nth(1).fill('7.5');
    await expect(page.getByTestId('week-total')).toHaveText('15.5');
    await page.getByRole('button', { name: 'Submit' }).click();
    await expect(page.getByText('Week sent for approval.')).toBeVisible();
    await expect(line.getByRole('spinbutton').first()).toBeDisabled();

    // The manager approves it (snapshot of the rate) and then sends it back
    await switchUser(page, USERS.manager);
    await page.goto('./timesheets/review');
    await page
      .getByRole('row', { name: new RegExp(`${week.label}.*Marta López`) })
      .getByRole('link')
      .click();
    // The pending approvals badge of the menu goes down without reloading the page
    const badge = page.getByTestId('badge-pendingApproval');
    const pending = Number(await badge.textContent());
    await page.getByRole('button', { name: 'Approve' }).click();
    await expect(page.getByTestId('billable')).toHaveText('€937.75'); // 15.5 h × €60.50
    await expect(badge).toHaveText(String(pending - 1));
    await page.getByRole('button', { name: 'Reject' }).click();
    await page.getByLabel('Reason for the employee').fill('Tuesday was a training day');
    await page.getByRole('dialog').getByRole('button', { name: 'Reject' }).click();
    await expect(page.getByText('Timesheet sent back to the employee.')).toBeVisible();

    // The employee reads the reason and discards the week
    await switchUser(page, USERS.employee);
    await page.goto(`./timesheets/mine?week=${week.iso}`);
    await expect(page.getByRole('alert')).toContainText('Tuesday was a training day');
    await page.getByRole('button', { name: 'Discard week' }).click();
    await page.getByRole('dialog').getByRole('button', { name: 'Discard week' }).click();
    await expect(page.getByText('No hours this week yet.')).toBeVisible();
  });

  test('moving to another week with unsaved hours asks first', async ({ page }) => {
    const week = randomFutureMonday();
    await login(page, USERS.employee);
    await page.goto(`./timesheets/mine?week=${week.iso}`);
    await addLine(page, /Vacation/);

    await page.getByRole('button', { name: 'Next week' }).click();
    const dialog = page.getByRole('dialog');
    await expect(dialog).toContainText('You have unsaved changes');
    await dialog.getByRole('button', { name: 'Cancel' }).click();
    await expect(page.getByTestId('timesheet-line')).toHaveCount(1);

    await page.getByRole('button', { name: 'Next week' }).click();
    await dialog.getByRole('button', { name: 'Discard' }).click();
    await expect(page.getByText('No hours this week yet.')).toBeVisible();
  });
});
