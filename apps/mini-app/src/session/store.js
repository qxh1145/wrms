import { getItem, removeItem, setItem } from "../zalo/storage.js";

export const SESSION_TOKEN_KEY = "cfrms.session.token";

export function readToken() {
  const value = getItem(SESSION_TOKEN_KEY);
  return value == null || value === "" ? null : String(value);
}

export function writeToken(token) {
  setItem(SESSION_TOKEN_KEY, token);
}

export function clearToken() {
  removeItem(SESSION_TOKEN_KEY);
}
