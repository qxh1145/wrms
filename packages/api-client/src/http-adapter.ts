/**
 * HTTP adapter registered by each client shell (web / Mini App) at startup (AD-1).
 * Generated Orval fetch functions call {@link customInstance}; they never import fetch directly.
 *
 * Orval fetch mutator signature: `(url, init?: RequestInit) => Promise<T>`.
 * Second parameter stays {@link RequestInit} so generated callers accept
 * `health({ signal })` without requiring `method` on the options object.
 */

export type HttpAdapter = <T>(url: string, init?: RequestInit) => Promise<T>;

let registeredAdapter: HttpAdapter | null = null;

/** Shell entrypoints call this once before any generated API function runs. */
export function registerHttpAdapter(adapter: HttpAdapter): void {
  registeredAdapter = adapter;
}

/** Test helper: clear the adapter between cases. */
export function clearHttpAdapter(): void {
  registeredAdapter = null;
}

export function getHttpAdapter(): HttpAdapter | null {
  return registeredAdapter;
}

/**
 * Orval mutator for the fetch client. Delegates to the shell-registered adapter.
 */
export const customInstance = <T>(url: string, init?: RequestInit): Promise<T> => {
  if (registeredAdapter == null) {
    throw new Error(
      '@cfrms/api-client: HTTP adapter is not registered. Call registerHttpAdapter() from the client shell before using generated API functions.',
    );
  }
  return registeredAdapter<T>(url, init);
};

export default customInstance;
