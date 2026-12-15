import { expect, test } from '@playwright/test';
import { USERS, login, menuLink } from './support/session';

test.describe('Employees', () => {
  test('a manager searches employees while typing', async ({ page }) => {
    await login(page, USERS.manager);
    await menuLink(page, 'Employees').click();
    await expect(page.getByRole('row')).toHaveCount(21); // header + first page of 20

    await page.getByLabel('Search by name, email or national id').fill('marta lopez');

    await expect(page.getByRole('row')).toHaveCount(2);
    await expect(page.getByRole('row', { name: /López, Marta/ })).toBeVisible();
    // Managers can browse but not edit
    await expect(page.getByRole('link', { name: 'Edit' })).toHaveCount(0);
  });

  test('an administrator edits an employee (and restores it)', async ({ page }) => {
    await login(page, USERS.admin);
    await page.goto('./employees');
    await page.getByLabel('Search by name, email or national id').fill('lozano');
    const row = page.getByRole('row', { name: /Lozano, Tomás/ });

    await row.getByRole('link', { name: 'Edit' }).click();
    await expect(page.getByLabel('First name')).toHaveValue('Tomás');
    await page.getByLabel('Hourly cost').fill('41.5');
    await page.getByRole('button', { name: 'Save' }).click();

    await expect(page).toHaveURL(/\/employees$/);
    await page.getByLabel('Search by name, email or national id').fill('lozano');
    await expect(row).toContainText('€41.50');

    await row.getByRole('link', { name: 'Edit' }).click();
    await page.getByLabel('Hourly cost').fill('39');
    await page.getByRole('button', { name: 'Save' }).click();
    await expect(page).toHaveURL(/\/employees$/);
  });

  test('the form checks the email asynchronously and protects unsaved changes', async ({
    page,
    baseURL,
  }) => {
    await login(page, USERS.admin);
    await page.goto('./employees/new');

    await page.getByLabel('National id').fill('12345678A');
    await page.getByLabel('Email').fill('marta.lopez@gep.example');
    await page.getByLabel('First name').click();

    await expect(page.getByText('This is not a valid DNI or NIE')).toBeVisible();
    await expect(page.getByText('Another employee has this email')).toBeVisible();

    // Leaving with unsaved changes asks first; cancelling keeps the user on the form
    await menuLink(page, 'Home').click();
    const dialog = page.getByRole('dialog');
    await expect(dialog).toContainText('You have unsaved changes');
    await dialog.getByRole('button', { name: 'Cancel' }).click();
    await expect(page).toHaveURL(/\/employees\/new$/);

    await menuLink(page, 'Home').click();
    await dialog.getByRole('button', { name: 'Discard' }).click();
    // Home is the base URL: / with ng serve, /en/ with the production build
    await expect(page).toHaveURL(baseURL!);
  });
});
