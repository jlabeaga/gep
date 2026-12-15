import { expect, test } from '@playwright/test';
import { USERS, login } from './support/session';

test.describe('Account', () => {
  // Only three demo accounts exist and the tests share them: this test never changes a password,
  // it checks the validations of the form and the answer of the server to a wrong current password.
  test('the change password form validates locally and against the server', async ({ page }) => {
    await login(page, USERS.employee);
    await page.getByTestId('user-menu').click();
    await page.getByRole('menuitem', { name: /Change password/ }).click();

    const current = page.getByLabel('Current password');
    const newPassword = page.getByLabel('New password', { exact: true });
    const confirm = page.getByLabel('Confirm new password');

    // Synchronous validators: strength and the cross-field confirmation
    await newPassword.fill('short');
    await confirm.fill('different1');
    await confirm.blur();
    await expect(
      page.getByText('At least 8 characters, with letters and digits').last(),
    ).toBeVisible();
    await expect(page.getByRole('alert')).toHaveText(/don't match/);

    // A valid form with a wrong current password: the server error lands on its field
    await current.fill('not-the-password1');
    await newPassword.fill('NewPassword1');
    await confirm.fill('NewPassword1');
    await page.getByRole('button', { name: 'Save' }).click();
    await expect(page.getByText('The current password is not correct')).toBeVisible();
  });
});
