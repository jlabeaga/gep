import { expect, test } from '@playwright/test';
import { USERS, login } from './support/session';

test.describe('Smoke', () => {
  test('switches to dark mode', async ({ page }) => {
    await login(page, USERS.employee);

    await page.getByTestId('theme-toggle').click();

    await expect(page.locator('body')).toHaveClass(/dark-theme/);
  });

  test('shows the not found page for unknown routes', async ({ page }) => {
    await page.goto('./this-route-does-not-exist');

    await expect(page.getByRole('heading', { name: 'Page not found' })).toBeVisible();
  });
});
