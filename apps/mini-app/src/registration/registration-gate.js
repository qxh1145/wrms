/**
 * Cổng đăng ký Story 1.9 trên vỏ hiện tại.
 * Đã/chưa đăng ký chỉ theo registeredAt.
 * @param {{ registeredAt?: string | null } | null | undefined} me
 */
export function shouldOpenRegistrationStep(me) {
  return Boolean(me) && me.registeredAt == null;
}

/**
 * @param {{ registeredAt?: string | null } | null | undefined} me
 */
export function shouldOpenSubmitDestination(me) {
  return Boolean(me) && me.registeredAt != null;
}
