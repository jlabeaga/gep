import { expect, test } from '@playwright/test';
import { USERS, login, menuLink } from './support/session';

/**
 * The e2e tests run against the real backend and database, so each test removes what it creates.
 * A unique suffix avoids clashes with data left behind by an interrupted run.
 */
const suffix = Date.now().toString(36).toUpperCase();

test.describe('Catalogs and clients', () => {
  test('only administrators see the administration menu', async ({ page, baseURL }) => {
    await login(page, USERS.manager);

    await expect(menuLink(page, 'Departments')).toHaveCount(0);

    // A direct URL doesn't help either: the route doesn't match, so the router goes home
    await page.goto('./catalogs/departments');
    // Home is the base URL: / with ng serve, /en/ with the production build
    await expect(page).toHaveURL(baseURL!);
  });

  test('an administrator creates, renames and deletes a department', async ({ page }) => {
    const code = `E2E-${suffix}`;
    await login(page, USERS.admin);
    await menuLink(page, 'Departments').click();
    await expect(page.getByRole('heading', { name: 'Departments' })).toBeVisible();

    await page.getByTestId('add').click();
    const dialog = page.getByRole('dialog');
    await dialog.getByLabel('Code').fill(code);
    await dialog.getByLabel('Name').fill('E2E department');
    await dialog.getByRole('button', { name: 'Save' }).click();
    const row = page.getByRole('row', { name: new RegExp(code) });
    await expect(row).toContainText('E2E department');

    await row.getByRole('button', { name: 'Edit' }).click();
    await dialog.getByLabel('Name').fill('E2E department renamed');
    await dialog.getByRole('button', { name: 'Save' }).click();
    await expect(row).toContainText('E2E department renamed');

    await row.getByRole('button', { name: 'Delete' }).click();
    await page.getByTestId('confirm').click();
    await expect(row).toHaveCount(0);
  });

  test('a duplicated code is reported next to the field', async ({ page }) => {
    await login(page, USERS.admin);
    await page.goto('./catalogs/activities');

    await page.getByTestId('add').click();
    const dialog = page.getByRole('dialog');
    await dialog.getByLabel('Code').fill('training');
    await dialog.getByLabel('Name').fill('Another training');
    await dialog.getByRole('button', { name: 'Save' }).click();

    await expect(dialog.getByText('This code is already used')).toBeVisible();
  });

  test('deleting a sector with clients fails with a clear message', async ({ page }) => {
    await login(page, USERS.admin);
    await page.goto('./catalogs/sectors');

    await page
      .getByRole('row', { name: /BANKING/ })
      .getByRole('button', { name: 'Delete' })
      .click();
    await page.getByTestId('confirm').click();

    await expect(page.getByText('It cannot be deleted because other data uses it.')).toBeVisible();
    await expect(page.getByRole('row', { name: /BANKING/ })).toBeVisible();
  });

  test('clients are filtered while typing and validated with the CIF rules', async ({ page }) => {
    await login(page, USERS.admin);
    await menuLink(page, 'Clients').click();

    await page.getByLabel('Search by name, tax id or sector').fill('clinicas');
    await expect(page.getByRole('row')).toHaveCount(2); // header + 1 client
    await expect(page.getByRole('row', { name: /Clínicas Vitalia/ })).toBeVisible();

    await page.getByTestId('add').click();
    const dialog = page.getByRole('dialog');
    await dialog.getByLabel('Tax id').fill('B12345678');
    await dialog.getByLabel('Name').click();
    await expect(dialog.getByText('This is not a valid CIF')).toBeVisible();
  });
});
