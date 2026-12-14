import { expect, test } from '@playwright/test';

test.describe('Smoke', () => {
  test('shows the application shell and switches to dark mode', async ({ page }) => {
    await page.goto('./');

    await expect(page.getByText('GEP', { exact: false }).first()).toBeVisible();

    await page.getByTestId('theme-toggle').click();
    await expect(page.locator('body')).toHaveClass(/dark-theme/);
  });

  test('shows the not found page for unknown routes', async ({ page }) => {
    await page.goto('./this-route-does-not-exist');

    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  });
});
