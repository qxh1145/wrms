/**
 * uploadImage tự viết (không dùng hàm sinh Orval) — AD-1 / Story 0.13.
 * Header Bearer + X-Client qua authenticatedShellFetch.
 * Kiểu thành công: { uploadId: string } (UploadResponse).
 */

import { authenticatedShellFetch } from "../http/adapter.js";
import { getApiBaseUrl } from "../http/base-url.js";

/**
 * @param {Blob|File} file
 * @param {string} source CAMERA | LIBRARY | WEB_CAPTURE
 * @param {{ baseUrl?: string, filename?: string, idempotencyKey?: string }} [options]
 * @returns {Promise<string>} uploadId
 */
export async function uploadImage(file, source, options = {}) {
  if (file == null) {
    throw new Error("uploadImage: file is required");
  }
  const baseUrl = options.baseUrl ?? getApiBaseUrl();
  const params = new URLSearchParams();
  if (source != null && String(source).trim() !== "") {
    params.set("source", String(source));
  }
  const qs = params.toString();
  const path = qs.length > 0 ? `/api/v1/uploads?${qs}` : `/api/v1/uploads`;

  const form = new FormData();
  const filename =
    options.filename ??
    (typeof File !== "undefined" && file instanceof File && file.name
      ? file.name
      : "image.jpg");
  form.append("file", file, filename);

  /** @type {Record<string, string>} */
  const extra = {};
  if (options.idempotencyKey) {
    extra["Idempotency-Key"] = options.idempotencyKey;
  }

  const result = await authenticatedShellFetch(
    path,
    {
      method: "POST",
      body: form,
      headers: extra,
    },
    { baseUrl },
  );

  if (result.status !== 200) {
    /** @type {Error & { status?: number, body?: unknown }} */
    const err = new Error(
      `POST /uploads → HTTP ${result.status} ${result.data?.code ?? ""}`.trim(),
    );
    err.status = result.status;
    err.body = result.data;
    throw err;
  }

  const uploadId = result.data?.uploadId;
  if (typeof uploadId !== "string" || uploadId.length === 0) {
    throw new Error("POST /uploads response missing uploadId");
  }
  return uploadId;
}
