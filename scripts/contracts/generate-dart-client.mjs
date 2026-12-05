import { spawnSync } from 'node:child_process';
import { existsSync, mkdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

import { dartDioAdditionalProperties } from './dart-client-props.mjs';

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
  `--additional-properties=${dartDioAdditionalProperties}`,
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

// Story 0.14: Flutter 3.50 / Dart 3.14 — bump SDK so build_runner + json_serializable work.
const pubspecPath = path.join(output, 'pubspec.yaml');
const pubspec = readFileSync(pubspecPath, 'utf8').replace(
  /sdk:\s*['"]?>=?3\.[0-9.]+ <4\.0\.0['"]?/,
  "sdk: '^3.14.0'",
);
writeFileSync(pubspecPath, pubspec);

console.log(`generate:dart-client OK — wrote ${path.relative(root, output)}`);
