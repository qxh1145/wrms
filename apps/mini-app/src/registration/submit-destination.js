/**
 * Điểm điều hướng đích sau đăng ký Story 1.9 và khi tài khoản đã đăng ký
 * bấm "Gửi phản ánh" (Q10 / D7).
 *
 * Đợt này đưa về tab Trang chủ hiện tại. Epic 2 sẽ đổi thân hàm này sang màn gửi
 * phản ánh; không tạo màn giữ chỗ.
 */

export const SUBMIT_DESTINATION_HOME = "home";

/**
 * @returns {"home"}
 */
export function resolveSubmitDestination() {
  return SUBMIT_DESTINATION_HOME;
}
