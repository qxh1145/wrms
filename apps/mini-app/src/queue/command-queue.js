/**
 * Khung hàng đợi gửi lại: Idempotency-Key ổn định, tải ảnh trước rồi gửi lệnh.
 * Endpoint nghiệp vụ có thể mô phỏng khi chưa có trên backend.
 *
 * Trạng thái lệnh:
 * - pending / awaiting_upload / awaiting_command: còn gửi lại được, giữ nguyên khóa.
 * - awaiting_consent: máy chủ trả 409 CONSENT_REQUIRED, chờ đồng ý rồi gửi lại cùng khóa.
 * - awaiting_update: máy chủ trả 426, chờ cập nhật Mini App rồi gửi lại.
 * - needs_repick: ảnh chưa tải lên và không còn file trong bộ nhớ.
 * - failed: máy chủ từ chối hẳn (4xx khác); giữ lại kèm lastError cho người dùng, không tự gửi lại.
 */

import { createMemoryKvStore } from "./kv-store.js";

const QUEUE_KEY = "cfrms.command_queue";

function newId() {
  if (typeof crypto !== "undefined" && crypto.randomUUID) {
    return crypto.randomUUID();
  }
  return `id-${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

/**
 * fetch() chỉ ném TypeError khi không có phản hồi HTTP; thông điệp khác nhau theo engine
 * ("Failed to fetch" trên Chromium, "Load failed" trên iOS WebKit, "NetworkError…" trên Firefox).
 * @param {any} error
 */
export function isNetworkError(error) {
  if (!error) {
    return false;
  }
  if (error.isNetworkError === true || error.code === "NETWORK_ERROR") {
    return true;
  }
  if (error.name === "TypeError" || error instanceof TypeError) {
    return true;
  }
  return error.name === "AbortError" || error.name === "TimeoutError";
}

/** Lỗi phía client không phải do lệnh sai: mất mạng hoặc chưa cấp được phiên. */
function isTransientClientError(error) {
  return isNetworkError(error) || error?.code === "SESSION_UNAVAILABLE";
}

/**
 * @param {number|null|undefined} status
 * @returns {"success"|"retry"|"update_required"|"rejected"}
 */
export function classifyHttpStatus(status) {
  if (typeof status !== "number" || status === 0) {
    return "retry";
  }
  if (status >= 200 && status < 300) {
    return "success";
  }
  if (status === 426) {
    return "update_required";
  }
  // 401 đã được lớp HTTP thử cấp phiên lại; còn 401 nghĩa là phiên chưa sẵn sàng, không phải lệnh sai.
  if (status === 401 || status === 408 || status === 429 || status >= 500) {
    return "retry";
  }
  return "rejected";
}

/**
 * @param {number|null} status
 * @param {any} body
 * @param {string} [fallbackMessage]
 */
function toLastError(status, body, fallbackMessage) {
  const code = body && typeof body === "object" && typeof body.code === "string" ? body.code : null;
  const message =
    body && typeof body === "object" && typeof body.message === "string"
      ? body.message
      : fallbackMessage ?? (status != null ? `HTTP ${status}` : "Lỗi không xác định");
  return { status, code, message };
}

/**
 * @param {{
 *   kv?: import('./kv-store.js').KvStore,
 *   uploadImage: (file: Blob|File, source: string, opts?: { idempotencyKey?: string }) => Promise<string>,
 *   sendCommand: (cmd: object) => Promise<{ status: number, data?: unknown }>,
 * }} deps
 */
export function createCommandQueue(deps) {
  const kv = deps.kv ?? createMemoryKvStore();
  const uploadImage = deps.uploadImage;
  const sendCommand = deps.sendCommand;

  async function readAll() {
    const raw = await kv.getItem(QUEUE_KEY);
    if (!raw) {
      return [];
    }
    try {
      const parsed = JSON.parse(raw);
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  }

  async function writeAll(items) {
    await kv.setItem(QUEUE_KEY, JSON.stringify(items));
  }

  /**
   * @param {{
   *   path: string,
   *   method?: string,
   *   body: object,
   *   images: Array<{ id: string, file: Blob|File, source: string, uploadId?: string|null }>,
   *   idempotencyKey?: string,
   * }} input
   */
  async function enqueue(input) {
    const items = await readAll();
    const command = {
      id: newId(),
      method: input.method ?? "POST",
      path: input.path,
      body: input.body,
      idempotencyKey: input.idempotencyKey ?? newId(),
      images: (input.images ?? []).map((img) => ({
        id: img.id,
        source: img.source,
        // Khóa riêng cho POST /uploads của ảnh này; gửi lại dùng đúng khóa để nhận lại uploadId cũ.
        uploadKey: newId(),
        // S8: chỉ persist uploadId; _file chỉ tồn tại trong bộ nhớ tiến trình hiện tại.
        uploadId: img.uploadId ?? null,
        _file: img.file,
      })),
      enqueuedAt: new Date().toISOString(),
      status: "pending",
      lastError: null,
    };
    items.push(command);
    await writeAll(stripRuntime(items));
    // Giữ _file trên object trả về cho flush cùng tiến trình.
    return command;
  }

  function stripRuntime(items) {
    return items.map((item) => ({
      id: item.id,
      method: item.method,
      path: item.path,
      body: item.body,
      idempotencyKey: item.idempotencyKey,
      images: (item.images ?? []).map((img) => ({
        id: img.id,
        source: img.source,
        uploadKey: img.uploadKey ?? null,
        uploadId: img.uploadId ?? null,
      })),
      enqueuedAt: item.enqueuedAt,
      status: item.status,
      lastError: item.lastError,
    }));
  }

  async function list() {
    return readAll();
  }

  /** @param {string} commandId */
  async function getById(commandId) {
    const items = await readAll();
    return items.find((item) => item.id === commandId) ?? null;
  }

  /**
   * @param {any} working
   * @param {string} status
   * @param {{ status: number|null, code: string|null, message: string }} lastError
   * @param {string} reason
   * @param {unknown} [error]
   */
  async function stop(working, status, lastError, reason, error) {
    working.status = status;
    working.lastError = lastError;
    await persistPartial(working);
    return { ok: false, reason, command: working, error };
  }

  /**
   * Tải ảnh còn thiếu uploadId, rồi gửi lệnh với cùng Idempotency-Key.
   * Lệnh `failed` chỉ gửi lại khi người dùng chủ động (`runtime.retryFailed`).
   * @param {object} command — có thể còn `_file` trong bộ nhớ tiến trình
   * @param {{ filesByImageId?: Record<string, Blob|File>, retryFailed?: boolean }} [runtime]
   */
  async function flush(command, runtime = {}) {
    const working = {
      ...command,
      images: (command.images ?? []).map((img) => ({ ...img })),
    };

    if (working.status === "failed" && !runtime.retryFailed) {
      return { ok: false, reason: "failed", command: working };
    }

    if (working.images.some((img) => !img.uploadId && !img.uploadKey)) {
      for (const img of working.images) {
        img.uploadKey = img.uploadKey ?? newId();
      }
      await persistPartial(working);
    }

    for (const img of working.images) {
      if (img.uploadId) {
        continue;
      }
      const file = img._file ?? runtime.filesByImageId?.[img.id];
      if (!file) {
        // S8: không khôi phục được ảnh thô → cần chọn lại trước khi gửi.
        return stop(
          working,
          "needs_repick",
          { status: null, code: "MISSING_FILE", message: `missing_file:${img.id}` },
          "needs_repick",
        );
      }
      try {
        img.uploadId = await uploadImage(file, img.source, { idempotencyKey: img.uploadKey });
      } catch (error) {
        const err = /** @type {any} */ (error);
        if (isTransientClientError(err)) {
          return stop(working, "awaiting_upload", toLastError(null, null, err?.message), "upload_failed", err);
        }
        if (typeof err?.status !== "number") {
          throw err;
        }
        const lastError = toLastError(err.status, err.body, err.message);
        const kind = classifyHttpStatus(err.status);
        if (kind === "update_required") {
          return stop(working, "awaiting_update", lastError, "update_required", err);
        }
        if (kind === "rejected") {
          return stop(working, "failed", lastError, "upload_rejected", err);
        }
        return stop(working, "awaiting_upload", lastError, "upload_failed", err);
      }
    }

    await persistPartial(working);

    const payload = {
      ...working.body,
      imageUploadIds: working.images.map((img) => img.uploadId),
    };

    let response;
    try {
      response = await sendCommand({
        method: working.method,
        path: working.path,
        body: payload,
        idempotencyKey: working.idempotencyKey,
      });
    } catch (error) {
      const err = /** @type {any} */ (error);
      if (isTransientClientError(err)) {
        return stop(working, "awaiting_command", toLastError(null, null, err?.message), "command_network", err);
      }
      if (typeof err?.status !== "number") {
        throw err;
      }
      response = { status: err.status, data: err.body };
    }

    const kind = classifyHttpStatus(response?.status);
    if (kind === "success") {
      await remove(working.id);
      return { ok: true, response, command: working };
    }
    const lastError = toLastError(response?.status ?? null, response?.data);
    if (response?.status === 409 && lastError.code === "CONSENT_REQUIRED") {
      return stop(working, "awaiting_consent", lastError, "consent_required");
    }
    if (kind === "update_required") {
      return stop(working, "awaiting_update", lastError, "update_required");
    }
    if (kind === "rejected") {
      return stop(working, "failed", lastError, "command_rejected");
    }
    return stop(working, "awaiting_command", lastError, "command_retry");
  }

  async function persistPartial(command) {
    const items = await readAll();
    const index = items.findIndex((item) => item.id === command.id);
    const persisted = stripRuntime([command])[0];
    if (index >= 0) {
      items[index] = persisted;
    } else {
      items.push(persisted);
    }
    await writeAll(items);
  }

  async function remove(commandId) {
    const items = await readAll();
    const next = items.filter((item) => item.id !== commandId);
    await writeAll(next);
    return next.length < items.length;
  }

  return {
    enqueue,
    flush,
    list,
    getById,
    remove,
    QUEUE_KEY,
  };
}
