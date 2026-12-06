import { spawnSync } from 'node:child_process';
import {
  mkdtempSync,
  rmSync,
  existsSync,
  readdirSync,
  readFileSync,
  writeFileSync,
  statSync,
  mkdirSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

import { dartDioAdditionalProperties } from './dart-client-props.mjs';

function patchGeneratedPubspec(dir) {
  const pubspecPath = path.join(dir, 'pubspec.yaml');
  const pubspec = readFileSync(pubspecPath, 'utf8').replace(
    /sdk:\s*['"]?>=?3\.[0-9.]+ <4\.0\.0['"]?/,
    "sdk: '^3.14.0'",
  );
  writeFileSync(pubspecPath, pubspec);
}

function shouldCompare(rel) {
  if (rel.endsWith('.g.dart')) return false;
  if (rel === 'pubspec.lock') return false;
  if (rel === '.gitignore') return false;
  if (rel.startsWith('.dart_tool/')) return false;
  return true;
}

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const input = path.join(root, 'contracts', 'openapi.json');
const committedDir = path.join(root, 'apps', 'mobile', 'lib', 'api', 'generated');
const tempRoot = mkdtempSync(path.join(tmpdir(), 'cfrms-dart-client-'));
const freshDir = path.join(tempRoot, 'generated');

function fail(message) {
  console.error(message);
  rmSync(tempRoot, { recursive: true, force: true });
  process.exit(1);
}

function listFiles(dir) {
  if (!existsSync(dir)) {
    return [];
  }
  const out = [];
  const walk = (current) => {
    for (const entry of readdirSync(current)) {
      const full = path.join(current, entry);
      if (statSync(full).isDirectory()) {
        walk(full);
      } else {
        out.push(path.relative(dir, full).split(path.sep).join('/'));
      }
    }
  };
  walk(dir);
  return out.sort();
}

if (!existsSync(input)) {
  fail(`Missing ${input}`);
}
if (!existsSync(committedDir)) {
  fail(`Missing committed Dart client at ${committedDir}. Run pnpm generate:dart-client.`);
}

mkdirSync(freshDir, { recursive: true });
const args = [
  'exec',
  'openapi-generator-cli',
  'generate',
  '-i',
  input,
  '-g',
  'dart-dio',
  '-o',
  freshDir,
  `--additional-properties=${dartDioAdditionalProperties}`,
  '--skip-validate-spec',
];

const generate = spawnSync(process.platform === 'win32' ? 'pnpm.cmd' : 'pnpm', args, {
  cwd: root,
  encoding: 'utf8',
  shell: process.platform === 'win32',
});
if (generate.status !== 0) {
  fail(`Dart regenerate failed:\n${generate.stdout}\n${generate.stderr}`);
}

patchGeneratedPubspec(freshDir);

const committed = listFiles(committedDir).filter(shouldCompare);
const fresh = listFiles(freshDir).filter(shouldCompare);
if (committed.join('\n') !== fresh.join('\n')) {
  fail(
    `Generated Dart file set drifted.\nCommitted:\n${committed.join('\n')}\nFresh:\n${fresh.join('\n')}`,
  );
}

for (const rel of committed) {
  const a = readFileSync(path.join(committedDir, rel), 'utf8').replace(/\r\n/g, '\n');
  const b = readFileSync(path.join(freshDir, rel), 'utf8').replace(/\r\n/g, '\n');
  if (a !== b) {
    fail(`Generated Dart content drifted: apps/mobile/lib/api/generated/${rel}`);
  }
}

rmSync(tempRoot, { recursive: true, force: true });
console.log('check:dart-client OK — apps/mobile/lib/api/generated matches dart-dio output');
