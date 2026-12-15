import { Locator, Page, expect } from '@playwright/test';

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

/** Logs out through the user menu, so that another user can log in. */
export async function logout(page: Page): Promise<void> {
  await page.getByTestId('user-menu').click();
  await page.getByTestId('logout').click();
  await expect(page.getByRole('button', { name: 'Sign in' })).toBeVisible();
}

/** Logs out the current user and logs in as another one. */
export async function switchUser(page: Page, email: string): Promise<void> {
  await logout(page);
  await login(page, email);
}

/**
 * A link of the side menu: the pages also have links with similar names (Clients, Projects...).
 * The name is a prefix because some entries end with a counter ("My timesheet 2 pending").
 */
export function menuLink(page: Page, name: string): Locator {
  return page
    .getByRole('navigation', { name: 'Main menu' })
    .getByRole('link', { name: new RegExp(`^${name}( |$)`) });
}
