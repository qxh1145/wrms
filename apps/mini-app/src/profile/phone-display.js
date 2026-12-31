/**
 * Hiển thị số đã lưu dạng `0XXXXXXXXX` thành `0XXX XXX XXX`.
 * @param {unknown} phone
 * @returns {string}
 */
export function formatResidentPhone(phone) {
  if (typeof phone !== "string") {
    return "";
  }
  const digits = phone.replace(/\s+/g, "");
  if (!/^0\d{9}$/.test(digits)) {
    return digits;
  }
  return `${digits.slice(0, 4)} ${digits.slice(4, 7)} ${digits.slice(7)}`;
}
