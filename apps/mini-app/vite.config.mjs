import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import zaloMiniApp from "zmp-vite-plugin";

export default defineConfig({
  // zmp-vite-plugin + @vitejs/plugin-react transpile luôn cả `workspace:*`
  // `@cfrms/api-client` (exports trỏ tới `.ts` trong packages/api-client).
  plugins: [zaloMiniApp(), react()],
  server: {
    fs: {
      // Cho phép Vite đọc nguồn workspace `@cfrms/api-client` ngoài apps/mini-app.
      allow: ["../.."],
    },
  },
});
