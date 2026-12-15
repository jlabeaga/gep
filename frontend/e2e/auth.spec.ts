import { expect, test } from '@playwright/test';
import { USERS, login } from './support/session';

test.describe('Authentication', () => {
  test('redirects anonymous users to the login page and back after logging in', async ({
    page,
  }) => {
    await page.goto('./account/password');

    await expect(page).toHaveURL(/\/login\?returnUrl=%2Faccount%2Fpassword/);

    await page.getByLabel('Email').fill(USERS.employee);
    await page.getByLabel('Password', { exact: true }).fill('password');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await expect(page).toHaveURL(/\/account\/password$/);
    await expect(page.getByRole('heading', { name: 'Change password' })).toBeVisible();
  });

  test('shows an error with wrong credentials', async ({ page }) => {
    await page.goto('./login');
    await page.getByLabel('Email').fill(USERS.employee);
    await page.getByLabel('Password', { exact: true }).fill('wrong-password');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await expect(page.getByRole('alert')).toContainText('Invalid email or password');
  });

  test('shows role specific content and logs out', async ({ page }) => {
    await login(page, USERS.manager);

    await expect(page.getByTestId('manager-card')).toBeVisible();
    await expect(page.getByTestId('admin-card')).toHaveCount(0);

    await page.getByTestId('user-menu').click();
    await page.getByTestId('logout').click();

    await expect(page).toHaveURL(/\/login/);
  });

  test('keeps the session after a page reload', async ({ page }) => {
    await login(page, USERS.admin);

    await page.reload();

    await expect(page.getByTestId('admin-card')).toBeVisible();
  });
});
