import { defineConfig, devices } from '@playwright/test';

/**
 * End-to-end tests (e2e/*.spec.ts).
 *
 * By default Playwright starts `ng serve` itself (the backend must be running for tests that call
 * the API). Set E2E_BASE_URL to run against an already running app, e.g. the dockerized stack:
 *   E2E_BASE_URL=http://localhost:8081/en/ npm run e2e
 */
const baseURL = process.env['E2E_BASE_URL'] ?? 'http://localhost:4200/';

export default defineConfig({
  testDir: './e2e',
  fullyParallel: true,
  forbidOnly: !!process.env['CI'],
  retries: process.env['CI'] ? 1 : 0,
  reporter: process.env['CI'] ? [['list'], ['html', { open: 'never' }]] : 'list',
  use: {
    baseURL,
    trace: 'retain-on-failure',
  },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
  webServer: process.env['E2E_BASE_URL']
    ? undefined
    : {
        command: 'npm start',
        url: 'http://localhost:4200',
        reuseExistingServer: !process.env['CI'],
        timeout: 120_000,
      },
});
