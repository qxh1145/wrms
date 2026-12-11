import { readFileSync } from "node:fs";
import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";
import zaloMiniApp from "zmp-vite-plugin";

const pkg = JSON.parse(readFileSync(new URL("./package.json", import.meta.url), "utf8"));
// Vite nạp biến VITE_* từ process.env sau khi đọc file cấu hình này.
process.env.VITE_APP_VERSION = pkg.version;

export default defineConfig(({ command, mode }) => {
  const env = loadEnv(mode, process.cwd(), "VITE_");
  // Bản production (dùng cho zmp deploy) không được rơi về localhost; `--mode check` chỉ để CI đo kích thước.
  if (command === "build" && mode === "production" && !env.VITE_API_BASE?.trim()) {
    throw new Error("Thiếu VITE_API_BASE cho bản build production của Mini App.");
  }

  return {
    // zmp-vite-plugin + @vitejs/plugin-react transpile luôn cả `workspace:*`
    // `@cfrms/api-client` (exports trỏ tới `.ts` trong packages/api-client).
    plugins: [zaloMiniApp(), react()],
    server: {
      fs: {
        // Cho phép Vite đọc nguồn workspace `@cfrms/api-client` ngoài apps/mini-app.
        allow: ["../.."],
      },
    },
  };
});
