import { readFileSync } from "node:fs";
import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";
import zaloMiniApp from "zmp-vite-plugin";

const pkg = JSON.parse(readFileSync(new URL("./package.json", import.meta.url), "utf8"));
// Vite nạp biến VITE_* từ process.env sau khi đọc file cấu hình này.
process.env.VITE_APP_VERSION = pkg.version;

export default defineConfig(({ command, mode }) => {
  const env = loadEnv(mode, process.cwd(), "VITE_");
  // Bản production (dùng cho zmp deploy) không được rơi về localhost hay HTTP thường; `--mode check` chỉ để CI đo kích thước.
  if (command === "build" && mode === "production") {
    const apiBase = env.VITE_API_BASE?.trim();
    if (!apiBase) {
      throw new Error("Thiếu VITE_API_BASE cho bản build production của Mini App.");
    }
    let parsed;
    try {
      parsed = new URL(apiBase);
    } catch {
      throw new Error("VITE_API_BASE không phải URL hợp lệ cho bản build production của Mini App.");
    }
    if (parsed.protocol !== "https:") {
      throw new Error("VITE_API_BASE phải dùng HTTPS cho bản build production của Mini App.");
    }
    const buildCommit = env.VITE_BUILD_COMMIT?.trim();
    if (process.env.VITE_REQUIRE_BUILD_COMMIT === "1" && !/^[0-9a-f]{40}$/i.test(buildCommit ?? "")) {
      throw new Error("Thiếu VITE_BUILD_COMMIT (40 ký tự SHA) khi build bản phát hành demo.");
    }
  }

  return {
    // zmp-vite-plugin + @vitejs/plugin-react transpile luôn cả `workspace:*`
    // `@cfrms/api-client` (exports trỏ tới `.ts` trong packages/api-client).
    plugins: [zaloMiniApp(), react()],
    optimizeDeps: {
      include: ["maplibre-gl", "pmtiles"],
    },
    build: {
      target: "es2020",
    },
    server: {
      fs: {
        // Cho phép Vite đọc nguồn workspace `@cfrms/api-client` ngoài apps/mini-app.
        allow: ["../.."],
      },
    },
  };
});
