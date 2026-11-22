import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import zaloMiniApp from "zmp-vite-plugin";

// Ghi mỗi request tới dev server (khi chạy `zmp start -D`): biết điện thoại có gọi tới không, và origin nó gửi (S5).
const logRequests = {
  name: "spike-log-requests",
  configureServer(server) {
    server.middlewares.use((req, _res, next) => {
      console.log(`[dev] ${req.method} ${req.url} origin=${req.headers.origin ?? "-"} ua=${(req.headers["user-agent"] ?? "-").slice(0, 80)}`);
      next();
    });
  },
};

export default defineConfig({
  plugins: [zaloMiniApp(), react(), logRequests],
});
