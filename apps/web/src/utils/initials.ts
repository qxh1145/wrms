/**
 * Computes a single uppercase display initial from `fullName` or fallback `username`,
 * ignoring whitespace-only values and slicing Unicode code points safely.
 */
export function initialsOf(
  fullName: string | null | undefined,
  username?: string | null | undefined,
): string {
  const source = fullName?.trim() || username?.trim() || '';
  if (!source) {
    return '?';
  }
  const parts = source.split(/\s+/);
  const last = parts[parts.length - 1] ?? '';
  const firstCodePoint = [...last][0];
  return firstCodePoint ? firstCodePoint.toUpperCase() : '?';
}
