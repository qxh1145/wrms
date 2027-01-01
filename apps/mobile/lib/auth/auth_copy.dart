/// Copy deck ids used by Mobile-1, Mobile-2, and Mobile-12 (Story 1.6, Story 1.7).
abstract final class AuthCopy {
  static const loginTitle = 'WRMS · Phường Hòa Xuân';
  static const loginButton = 'Đăng nhập';
  static const logoutButton = 'Đăng xuất';
  static const changePasswordButton = 'Đổi mật khẩu';
  static const helpAdmin =
      'Quên mật khẩu hoặc bị khóa: liên hệ Admin của phường.';
  static const passwordHint =
      'Tối thiểu 8 ký tự, khác mật khẩu hiện tại.';
  static const passwordMismatch = 'Hai lần nhập mật khẩu mới chưa khớp.';
  static const passwordRule =
      'Mật khẩu mới cần ít nhất 8 ký tự và khác mật khẩu hiện tại.';
  static const passwordRequired = 'Đổi mật khẩu để tiếp tục.';
  static const changePasswordTitle = 'Đổi mật khẩu';
  static const loginFailed = 'Đăng nhập không thành công. Vui lòng thử lại.';
  static const changePasswordFailed =
      'Đổi mật khẩu không thành công. Vui lòng thử lại.';
  static const usernameRequired = 'Vui lòng nhập tên đăng nhập.';
  static const passwordEmpty = 'Vui lòng nhập mật khẩu.';
  static const currentPasswordRequired = 'Vui lòng nhập mật khẩu hiện tại.';
  static const passwordChanged = 'Đã đổi mật khẩu.';
  static const wrongPlatformFallback =
      'Tài khoản này dùng WRMS trên web, không đăng nhập trên app.';
  static const offlineAction =
      'Không có kết nối mạng. Chưa gửi được; chữ đã nhập vẫn giữ.';
  static const sending = 'Đang gửi…';
  static const usernameLabel = 'Tên đăng nhập';
  static const passwordLabel = 'Mật khẩu';
  static const currentPasswordLabel = 'Mật khẩu hiện tại';
  static const newPasswordLabel = 'Mật khẩu mới';
  static const confirmPasswordLabel = 'Nhập lại mật khẩu mới';
  static const passwordToggle = 'Hiện hoặc ẩn mật khẩu';
  static const bootstrapRetry = 'Thử lại';
  static const bootstrapNetworkError =
      'Không tải được phiên. Kiểm tra mạng và thử lại.';
  static const bootstrapFailed =
      'Không kiểm tra được phiên đăng nhập. Vui lòng thử lại.';

  // Navigation tabs (Story 1.7).
  static const pendingTab = 'Cần xử lý';
  static const tasksTab = 'Nhiệm vụ';
  static const notificationsTab = 'Thông báo';
  static const profileTab = 'Hồ sơ';
  static const placeholderTabMessage =
      'Màn hình này sẽ được bổ sung ở các story tiếp theo.';

  // Profile screen (Mobile-12).
  static const profileTitle = 'Hồ sơ';
  static const saveProfileButton = 'Lưu hồ sơ';
  static const profileSaved = 'Đã cập nhật hồ sơ.';
  static const profileUpdateFailed =
      'Không thể cập nhật hồ sơ. Vui lòng thử lại.';
  static const profileRefreshFailed =
      'Không tải được dữ liệu hồ sơ mới nhất. Đang hiển thị bản lưu gần đây.';
  static const changeAvatarButton = 'Đổi ảnh';
  static const removeAvatarButton = 'Xóa ảnh';
  static const avatarUpdated = 'Đã cập nhật ảnh đại diện.';
  static const avatarRemoved = 'Đã xóa ảnh đại diện.';
  static const avatarUpdateFailed =
      'Không thể cập nhật ảnh đại diện. Vui lòng thử lại.';
  static const pickFromGallery = 'Chọn từ thư viện';
  static const takePhoto = 'Chụp ảnh';
  static const fullNameLabel = 'Họ và tên';
  static const yearOfBirthLabel = 'Năm sinh';
  static const phoneLabel = 'Số điện thoại';
  static const emailLabel = 'Email';
  static const roleLabel = 'Vai trò';
  static const unitLabel = 'Đơn vị xử lý';
  static const positionLabel = 'Chức vụ';
  static const notUpdated = '—';
  static const profileAdminNote =
      'Tên đăng nhập, vai trò, phòng ban và chức vụ do Admin quản lý.';
  static const fullNameRequired = 'Vui lòng nhập họ và tên.';
  static const fullNameMaxLength = 'Họ và tên tối đa 120 ký tự.';
  static const yearOfBirthInvalid = 'Năm sinh không hợp lệ.';
  static const phoneInvalid = 'Số điện thoại không hợp lệ (tối đa 20 ký tự).';
  static const emailInvalid = 'Email không hợp lệ (tối đa 254 ký tự).';
}
