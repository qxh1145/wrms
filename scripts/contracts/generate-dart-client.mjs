import { spawnSync } from 'node:child_process';
import { existsSync, mkdirSync, rmSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const input = path.join(root, 'contracts', 'openapi.json');
const output = path.join(root, 'apps', 'mobile', 'lib', 'api', 'generated');

if (!existsSync(input)) {
  console.error(`Missing ${input}. Generate it from apps/api first.`);
  process.exit(1);
}

rmSync(output, { recursive: true, force: true });
mkdirSync(output, { recursive: true });

const args = [
  'exec',
  'openapi-generator-cli',
  'generate',
  '-i',
  input,
  '-g',
  'dart-dio',
  '-o',
  output,
  '--additional-properties=pubName=cfrms_api,pubLibrary=cfrms_api.api,serializationLibrary=json_serializable,legacyDiscriminatorBehavior=false',
  '--skip-validate-spec',
];

const result = spawnSync(process.platform === 'win32' ? 'pnpm.cmd' : 'pnpm', args, {
  cwd: root,
  encoding: 'utf8',
  shell: process.platform === 'win32',
  stdio: 'inherit',
});

if (result.status !== 0) {
  process.exit(result.status ?? 1);
}

console.log(`generate:dart-client OK — wrote ${path.relative(root, output)}`);
