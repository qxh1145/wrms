/** Base URL backend local (Compose mặc định cổng 8080). */
export function getApiBaseUrl() {
  const env =
    typeof import.meta !== "undefined"
      ? /** @type {{ env?: Record<string, string|undefined> }} */ (import.meta)
          .env
      : undefined;
  const fromEnv = env?.VITE_API_BASE;
  if (typeof fromEnv === "string" && fromEnv.trim() !== "") {
    return fromEnv.replace(/\/$/, "");
  }
  return "http://localhost:8080";
}
