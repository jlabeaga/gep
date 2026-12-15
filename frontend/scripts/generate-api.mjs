// Regenerates the typed HTTP client from the backend OpenAPI contract (../api/openapi.json).
//
// 1. Removes the previous output, so services of deleted endpoints don't linger.
// 2. Runs openapi-generator (settings in openapitools.json).
// 3. Deletes generated files the app doesn't use (git script, README...).
import { execSync } from 'node:child_process';
import { rmSync } from 'node:fs';
import { join } from 'node:path';

const OUTPUT = 'src/app/core/api';
const UNUSED = [
  '.gitignore',
  '.openapi-generator-ignore',
  '.openapi-generator',
  'git_push.sh',
  'README.md',
];

rmSync(OUTPUT, { recursive: true, force: true });
execSync('npx openapi-generator-cli generate --generator-key gep', { stdio: 'inherit' });
UNUSED.forEach((file) => rmSync(join(OUTPUT, file), { recursive: true, force: true }));
console.log(`API client generated in ${OUTPUT}`);
