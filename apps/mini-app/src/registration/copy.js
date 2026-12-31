/** Câu chữ 2a ZALO — `[ASSUMPTION]` chờ duyệt (D8 / Q12). */

export const REG_2A_TITLE = "Vì sao cần số điện thoại";
export const REG_2A_BODY =
  "Cán bộ phường dùng số này để liên hệ khi cần làm rõ phản ánh. Số không dùng cho việc khác và không gửi ra ngoài UBND phường.";
export const REG_2A_ZALO_CONFIRM =
  "Mini App sẽ dùng tài khoản Zalo của bạn. Chỉ cần số điện thoại, không mật khẩu và không mã SMS.";
export const REG_2A_STEP = "Đăng ký lần đầu · 1/2";
export const REG_2A_SHARE = "Chia sẻ";
export const REG_2A_SHARE_AGAIN = "Chia sẻ lại";
export const REG_2A_RETRY = "Thử lại";
export const ERR_PHONE_DENIED = "Cần số điện thoại để gửi phản ánh.";
export const ERR_PHONE_GENERIC = "Không lấy được số điện thoại lúc này.";
export const ERR_PHONE_EXPIRED =
  "Phiên chia sẻ số điện thoại đã hết hạn. Chia sẻ lại để tiếp tục.";
export const ERR_ZALO = "Chưa kết nối được với Zalo.";
export const ERR_NETWORK = "Không thể kết nối tới máy chủ. Vui lòng thử lại.";
export const ERR_RATE_LIMITED = "Quá nhiều yêu cầu. Vui lòng thử lại sau.";

/**
 * @param {string | null} reason
 * @returns {string}
 */
export function registrationPrimaryLabel(reason) {
  if (!reason) {
    return REG_2A_SHARE;
  }
  if (reason === "expired") {
    return REG_2A_SHARE_AGAIN;
  }
  return REG_2A_RETRY;
}

/**
 * @param {string} reason
 * @returns {string}
 */
export function messageForRegistrationReason(reason) {
  switch (reason) {
    case "denied":
      return ERR_PHONE_DENIED;
    case "expired":
      return ERR_PHONE_EXPIRED;
    case "unavailable":
      return ERR_ZALO;
    case "network":
      return ERR_NETWORK;
    case "rate-limited":
      return ERR_RATE_LIMITED;
    default:
      return ERR_PHONE_GENERIC;
  }
}
