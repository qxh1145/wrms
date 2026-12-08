// Gói Mini App: tổng www/ < 10 MB, mỗi file < 3 MB (MB thập phân 10^6).
import { readdirSync, statSync } from "node:fs";
import { join } from "node:path";
import { fileURLToPath } from "node:url";

const MB = 1_000_000;
const dir = fileURLToPath(new URL("../www/", import.meta.url));

let files;
try {
  files = readdirSync(dir, { recursive: true })
    .map((f) => ({ f, st: statSync(join(dir, f)) }))
    .filter((x) => x.st.isFile())
    .map(({ f, st }) => ({ f, size: st.size }));
} catch (error) {
  console.error("Không đọc được www/ — chạy build trước.", error.message);
  process.exit(1);
}

const total = files.reduce((s, x) => s + x.size, 0);
const largest = files.reduce((a, b) => (b.size > a.size ? b : a), {
  f: "-",
  size: 0,
});
const mb = (n) => `${(n / MB).toFixed(2)} MB`;

console.log(`www/: ${files.length} file, tổng ${total} byte (${mb(total)})`);
console.log(
  `File lớn nhất: ${largest.f} ${largest.size} byte (${mb(largest.size)})`,
);

if (total >= 10 * MB || largest.size >= 3 * MB) {
  console.error("Vượt ngưỡng: tổng phải < 10 MB, mỗi file < 3 MB");
  process.exit(1);
}
