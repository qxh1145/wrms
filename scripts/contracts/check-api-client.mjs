import { spawnSync } from 'node:child_process';
import {
  mkdtempSync,
  rmSync,
  existsSync,
  readdirSync,
  readFileSync,
  statSync,
  writeFileSync,
  mkdirSync,
  cpSync,
  symlinkSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const packageDir = path.join(root, 'packages', 'api-client');
const committedDir = path.join(packageDir, 'src', 'generated');
const contractPath = path.join(root, 'contracts', 'openapi.json');
const tempRoot = mkdtempSync(path.join(tmpdir(), 'cfrms-api-client-'));
const tempPackage = path.join(tempRoot, 'api-client');
const freshDir = path.join(tempPackage, 'src', 'generated');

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

if (!existsSync(committedDir)) {
  fail(`Missing committed TS client at ${committedDir}. Run pnpm generate:api-client.`);
}

mkdirSync(path.join(tempPackage, 'src'), { recursive: true });
cpSync(path.join(packageDir, 'src', 'http-adapter.ts'), path.join(tempPackage, 'src', 'http-adapter.ts'));
writeFileSync(
  path.join(tempPackage, 'package.json'),
  readFileSync(path.join(packageDir, 'package.json'), 'utf8'),
  'utf8',
);

// Reuse orval.config.ts; only rewrite the OpenAPI input path for the temp package layout.
const orvalConfig = readFileSync(path.join(packageDir, 'orval.config.ts'), 'utf8');
const patchedConfig = orvalConfig.replace(
  /target:\s*['"][^'"]+['"]/,
  `target: '${contractPath.split(path.sep).join('/')}'`,
);
if (patchedConfig === orvalConfig) {
  fail('Could not patch input.target in orval.config.ts for drift check.');
}
writeFileSync(path.join(tempPackage, 'orval.config.ts'), patchedConfig, 'utf8');

const nodeModules = path.join(packageDir, 'node_modules');
const rootNodeModules = path.join(root, 'node_modules');
const linkTarget = existsSync(nodeModules) ? nodeModules : rootNodeModules;
try {
  symlinkSync(linkTarget, path.join(tempPackage, 'node_modules'), 'junction');
} catch {
  // Fall back to running orval via root pnpm exec with config path.
}

const generate = spawnSync(
  process.platform === 'win32' ? 'pnpm.cmd' : 'pnpm',
  ['exec', 'orval', '--config', path.join(tempPackage, 'orval.config.ts')],
  {
    cwd: tempPackage,
    encoding: 'utf8',
    shell: process.platform === 'win32',
    env: { ...process.env, NODE_PATH: linkTarget },
  },
);
if (generate.status !== 0) {
  const retry = spawnSync(
    process.platform === 'win32' ? 'pnpm.cmd' : 'pnpm',
    ['--dir', packageDir, 'exec', 'orval', '--config', path.join(tempPackage, 'orval.config.ts')],
    { cwd: root, encoding: 'utf8', shell: process.platform === 'win32' },
  );
  if (retry.status !== 0) {
    fail(`Orval regenerate failed:\n${generate.stdout}\n${generate.stderr}\n${retry.stdout}\n${retry.stderr}`);
  }
}

const committed = listFiles(committedDir);
const fresh = listFiles(freshDir);
if (committed.join('\n') !== fresh.join('\n')) {
  fail(
    `Generated TS file set drifted.\nCommitted:\n${committed.join('\n')}\nFresh:\n${fresh.join('\n')}`,
  );
}

for (const rel of committed) {
  const a = readFileSync(path.join(committedDir, rel), 'utf8').replace(/\r\n/g, '\n');
  const b = readFileSync(path.join(freshDir, rel), 'utf8').replace(/\r\n/g, '\n');
  if (a !== b) {
    fail(`Generated TS content drifted: packages/api-client/src/generated/${rel}`);
  }
}

rmSync(tempRoot, { recursive: true, force: true });
console.log('check:api-client OK — packages/api-client/src/generated matches Orval output');
