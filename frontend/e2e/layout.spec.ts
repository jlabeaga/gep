import { expect, test } from '@playwright/test';
import { USERS, login, menuLink } from './support/session';

test.describe('Layout', () => {
  test.describe('on a phone', () => {
    test.use({ viewport: { width: 390, height: 844 } });

    test('the menu opens from the toolbar and closes after navigating', async ({ page }) => {
      await login(page, USERS.employee);
      const menu = page.getByRole('navigation', { name: 'Main menu' });
      await expect(menu).toBeHidden();

      await page.getByRole('button', { name: 'Toggle menu' }).click();
      await menuLink(page, 'My timesheet').click();

      await expect(page.getByRole('heading', { name: 'My timesheet' })).toBeVisible();
      await expect(menu).toBeHidden();
    });
  });

  test('switches the language keeping the session and the page', async ({ page, baseURL }) => {
    // ng serve builds one language only; the production build has one folder per language
    test.skip(!baseURL?.includes('/en/'), 'Needs the production build (E2E_BASE_URL=.../en/)');

    await login(page, USERS.employee);
    await menuLink(page, 'My timesheet').click();
    await page.getByRole('button', { name: 'Language' }).click();
    await page.getByRole('menuitem', { name: 'Español' }).click();

    await expect(page).toHaveURL(/\/es\/timesheets\/mine/);
    await expect(page.getByRole('heading', { name: 'Mi parte de horas' })).toBeVisible();
  });
});
