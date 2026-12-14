import { Page, expect } from '@playwright/test';

export const DEMO_PASSWORD = 'password';

export const USERS = {
  admin: 'admin@gep.example',
  manager: 'manager@gep.example',
  employee: 'employee@gep.example',
} as const;

/** Logs in through the UI and waits for the shell. */
export async function login(page: Page, email: string, password = DEMO_PASSWORD): Promise<void> {
  await page.goto('./login');
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page.getByTestId('user-menu')).toBeVisible();
}
