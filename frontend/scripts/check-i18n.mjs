// Compares the extracted source messages (src/locale/messages.json, created by `npm run i18n:extract`)
// with every translation file and reports missing and obsolete keys.
// The production build also fails on missing translations (i18nMissingTranslation: "error").
import { readFileSync } from 'node:fs';

const read = (file) => JSON.parse(readFileSync(file, 'utf8')).translations;
const source = read('src/locale/messages.json');
let failed = false;

for (const locale of ['es']) {
  const target = read(`src/locale/messages.${locale}.json`);
  const missing = Object.keys(source).filter((id) => !(id in target));
  const obsolete = Object.keys(target).filter((id) => !(id in source));
  if (missing.length || obsolete.length) {
    failed = true;
    console.error(`[${locale}] missing: ${missing.join(', ') || '-'}`);
    console.error(`[${locale}] obsolete: ${obsolete.join(', ') || '-'}`);
  }
}
console.log(failed ? 'i18n check failed' : 'i18n check passed');
process.exit(failed ? 1 : 0);
