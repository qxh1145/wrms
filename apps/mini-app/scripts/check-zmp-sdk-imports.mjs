/**
 * CI: mọi import (kể cả động) tới `zmp-sdk` phải nằm dưới apps/mini-app/src/zalo.
 */
import { readdirSync, readFileSync, statSync } from "node:fs";
import { join, relative, sep } from "node:path";
import { fileURLToPath } from "node:url";

const root = fileURLToPath(new URL("..", import.meta.url));
const srcRoot = join(root, "src");
// Có dấu phân cách cuối để `src/zalo-x/` không lọt qua.
const allowedPrefix = join(srcRoot, "zalo") + sep;

const IMPORT_RE =
  /(?:import\s*(?:[^'"\n]*?\s+from\s*)?|export\s+[^'"\n]*?\s+from\s*|import\s*\(\s*|require\s*\(\s*)['"]zmp-sdk(?:\/[^'"]*)?['"]/g;

function walk(dir, out = []) {
  for (const name of readdirSync(dir)) {
    if (name === "node_modules" || name === "www") {
      continue;
    }
    const path = join(dir, name);
    const st = statSync(path);
    if (st.isDirectory()) {
      walk(path, out);
    } else if (/\.(jsx?|tsx?|mjs|cjs)$/.test(name)) {
      out.push(path);
    }
  }
  return out;
}

const files = walk(srcRoot);
const violations = [];

for (const file of files) {
  const text = readFileSync(file, "utf8");
  if (!IMPORT_RE.test(text)) {
    IMPORT_RE.lastIndex = 0;
    continue;
  }
  IMPORT_RE.lastIndex = 0;
  if (!file.startsWith(allowedPrefix)) {
    violations.push(relative(root, file).replaceAll("\\", "/"));
  }
}

if (violations.length > 0) {
  console.error(
    "zmp-sdk chỉ được import trong src/zalo/. Vi phạm:\n" +
      violations.map((v) => `  - ${v}`).join("\n"),
  );
  process.exit(1);
}

console.log(
  `check-zmp-sdk-imports: OK (${files.length} file, chỉ cho phép dưới src/zalo/)`,
);
