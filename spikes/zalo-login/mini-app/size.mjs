// S6: gói Mini App dưới 10 MB, mỗi file dưới 3 MB. Đo trên www/ sau `pnpm build`.
import { readdirSync, statSync } from "node:fs";
import { join } from "node:path";
import { fileURLToPath } from "node:url";

// ponytail: MB thập phân (10^6), chặt hơn MiB; đổi nếu Zalo xác nhận tính theo MiB.
const MB = 1_000_000;
const dir = fileURLToPath(new URL("./www/", import.meta.url));
const files = readdirSync(dir, { recursive: true })
  .map((f) => ({ f, st: statSync(join(dir, f)) }))
  .filter((x) => x.st.isFile())
  .map(({ f, st }) => ({ f, size: st.size }));
const total = files.reduce((s, x) => s + x.size, 0);
const largest = files.reduce((a, b) => (b.size > a.size ? b : a), { f: "-", size: 0 });
const mb = (n) => (n / MB).toFixed(2) + " MB";

console.log(`www/: ${files.length} file, tổng ${total} byte (${mb(total)})`);
console.log(`File lớn nhất: ${largest.f} ${largest.size} byte (${mb(largest.size)})`);
if (total >= 10 * MB || largest.size >= 3 * MB) {
  console.error("Vượt ngưỡng: tổng phải < 10 MB, mỗi file < 3 MB");
  process.exit(1);
}
