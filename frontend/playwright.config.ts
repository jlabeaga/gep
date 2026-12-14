import { defineConfig, devices } from '@playwright/test';

/**
 * End-to-end tests (e2e/*.spec.ts) run against the real backend and database.
 *
 * By default Playwright starts both servers itself: the backend (which starts PostgreSQL with
 * Docker Compose) and `ng serve`. Running servers are reused locally.
 * Set E2E_BASE_URL to test an already running app instead, e.g. the dockerized stack:
 *   E2E_BASE_URL=http://localhost:8081/en/ npm run e2e
 */
const baseURL = process.env['E2E_BASE_URL'] ?? 'http://localhost:4200/';
const isCI = !!process.env['CI'];

export default defineConfig({
  testDir: './e2e',
  // Tests share one database: run files in parallel only when they don't modify shared data
  fullyParallel: false,
  workers: isCI ? 1 : undefined,
  forbidOnly: isCI,
  retries: isCI ? 1 : 0,
  reporter: isCI ? [['list'], ['html', { open: 'never' }]] : 'list',
  use: {
    baseURL,
    trace: 'retain-on-failure',
  },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
  webServer: process.env['E2E_BASE_URL']
    ? undefined
    : [
        {
          command: 'node scripts/start-backend.mjs',
          url: 'http://localhost:8080/actuator/health',
          reuseExistingServer: !isCI,
          timeout: 300_000,
        },
        {
          command: 'npm start',
          url: 'http://localhost:4200',
          reuseExistingServer: !isCI,
          timeout: 120_000,
        },
      ],
});
