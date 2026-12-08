/**
 * Khung hàng đợi gửi lại: Idempotency-Key ổn định, tải ảnh trước rồi gửi lệnh.
 * Endpoint nghiệp vụ có thể mô phỏng khi chưa có trên backend.
 */

import { createMemoryKvStore } from "./kv-store.js";

const QUEUE_KEY = "cfrms.command_queue";

function newId() {
  if (typeof crypto !== "undefined" && crypto.randomUUID) {
    return crypto.randomUUID();
  }
  return `id-${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

function isNetworkError(error) {
  if (!error) {
    return false;
  }
  if (error.name === "TypeError" && /fetch|network|Failed to fetch/i.test(error.message)) {
    return true;
  }
  if (error.code === "NETWORK_ERROR" || error.isNetworkError === true) {
    return true;
  }
  return false;
}

/**
 * @param {{
 *   kv?: import('./kv-store.js').KvStore,
 *   uploadImage: (file: Blob|File, source: string, opts?: object) => Promise<string>,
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
   * Tải ảnh còn thiếu uploadId, rồi gửi lệnh với cùng Idempotency-Key.
   * @param {object} command — có thể còn `_file` trong bộ nhớ tiến trình
   * @param {{ filesByImageId?: Record<string, Blob|File> }} [runtime]
   */
  async function flush(command, runtime = {}) {
    const working = {
      ...command,
      images: (command.images ?? []).map((img) => ({ ...img })),
    };

    for (const img of working.images) {
      if (img.uploadId) {
        continue;
      }
      const file = img._file ?? runtime.filesByImageId?.[img.id];
      if (!file) {
        // S8: không khôi phục được ảnh thô → cần chọn lại trước khi gửi.
        working.status = "needs_repick";
        working.lastError = `missing_file:${img.id}`;
        await persistPartial(working);
        return { ok: false, reason: "needs_repick", command: working };
      }
      try {
        img.uploadId = await uploadImage(file, img.source, {
          idempotencyKey: `${working.idempotencyKey}:upload:${img.id}`,
        });
      } catch (error) {
        if (isNetworkError(error) || error?.status == null) {
          working.status = "awaiting_upload";
          working.lastError = error?.message ?? String(error);
          await persistPartial(working);
          return { ok: false, reason: "upload_failed", command: working, error };
        }
        throw error;
      }
    }

    await persistPartial(working);

    const payload = {
      ...working.body,
      imageUploadIds: working.images.map((img) => img.uploadId),
    };

    try {
      const response = await sendCommand({
        method: working.method,
        path: working.path,
        body: payload,
        idempotencyKey: working.idempotencyKey,
      });
      await remove(working.id);
      return { ok: true, response, command: working };
    } catch (error) {
      if (isNetworkError(error)) {
        working.status = "awaiting_command";
        working.lastError = error?.message ?? String(error);
        await persistPartial(working);
        return { ok: false, reason: "command_network", command: working, error };
      }
      throw error;
    }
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
