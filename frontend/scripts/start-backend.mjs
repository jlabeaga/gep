// Starts the Spring Boot backend for the e2e tests (used by playwright.config.ts).
// spring-boot-docker-compose starts PostgreSQL from ../compose.yaml automatically.
import { spawn } from 'node:child_process';
import { resolve } from 'node:path';

const backendDir = resolve(import.meta.dirname, '..', '..', 'backend');
const windows = process.platform === 'win32';
const mavenWrapper = resolve(backendDir, windows ? 'mvnw.cmd' : 'mvnw');

// On Windows .cmd files can only be run through the shell; quote the path in case it has spaces
const child = spawn(`"${mavenWrapper}" -q -B spring-boot:run`, {
  cwd: backendDir,
  stdio: 'inherit',
  shell: true,
});
child.on('exit', (code) => process.exit(code ?? 0));
