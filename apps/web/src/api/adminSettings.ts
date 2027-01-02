import {
  listAdminSettings as listAdminSettingsRequest,
  updateAdminSetting as updateAdminSettingRequest,
  type AdminSettingItemResponse,
  type AdminSettingsResponse,
  type AdminUpdateSettingRequest,
  type SettingValueType,
} from '@cfrms/api-client';

import { unwrapApiResponse } from './errors';

export type {
  AdminSettingItemResponse,
  AdminSettingsResponse,
  AdminUpdateSettingRequest,
  SettingValueType,
};

export interface AdminSettingMeta {
  label: string;
  description: string;
  hint: string;
  multiline?: boolean;
}

export const ADMIN_SETTING_META: Record<string, AdminSettingMeta> = {
  min_mobile_app_version: {
    label: 'Phiên bản ứng dụng mobile tối thiểu',
    description: 'Phiên bản tối thiểu bắt buộc đối với ứng dụng Cán bộ phòng ban.',
    hint: 'Định dạng semver MAJOR.MINOR.PATCH (ví dụ: 0.1.0).',
  },
  default_processing_working_days: {
    label: 'Hạn xử lý mặc định (ngày làm việc)',
    description: 'Số ngày làm việc mặc định để tính hạn hoàn thành xử lý phản ánh.',
    hint: 'Số nguyên từ 1 đến 365.',
  },
  night_window_start: {
    label: 'Giờ bắt đầu khung giờ ban đêm',
    description: 'Mốc bắt đầu khung giờ ban đêm theo múi giờ hệ thống.',
    hint: 'Định dạng HH:mm (ví dụ: 22:00).',
  },
  night_window_end: {
    label: 'Giờ kết thúc khung giờ ban đêm',
    description: 'Mốc kết thúc khung giờ ban đêm theo múi giờ hệ thống.',
    hint: 'Định dạng HH:mm (ví dụ: 06:00).',
  },
  duplicate_radius_meters: {
    label: 'Bán kính phát hiện trùng lặp (mét)',
    description: 'Khoảng cách tối đa tính bằng mét để gợi ý phản ánh gần nhau.',
    hint: 'Số nguyên từ 1 đến 10000.',
  },
  max_photos_per_report: {
    label: 'Số ảnh tối đa mỗi phản ánh',
    description: 'Giới hạn số ảnh đính kèm cho một phản ánh.',
    hint: 'Số nguyên từ 1 đến 50.',
  },
  max_upload_size_mb: {
    label: 'Dung lượng tối đa mỗi tệp tải lên (MB)',
    description: 'Giới hạn dung lượng tối đa tính theo MB cho một tệp ảnh.',
    hint: 'Số nguyên dương, tối đa theo giới hạn tải lên của máy chủ (mặc định 25 MB).',
  },
  max_image_pixels: {
    label: 'Số điểm ảnh tối đa',
    description: 'Giới hạn tổng số pixel của một ảnh tải lên.',
    hint: 'Số nguyên từ 1 đến 200000000.',
  },
  upload_daily_limit: {
    label: 'Giới hạn lượt tải ảnh mỗi ngày',
    description: 'Số lượng ảnh tối đa một tài khoản được tải lên trong ngày.',
    hint: 'Số nguyên từ 1 đến 5000.',
  },
  upload_daily_quota_mb: {
    label: 'Hạn mức dung lượng tải ảnh mỗi ngày (MB)',
    description: 'Tổng dung lượng tối đa tính theo MB trong ngày cho một tài khoản.',
    hint: 'Số nguyên từ 1 đến 10000.',
  },
  signed_url_ttl_seconds: {
    label: 'Thời hạn URL tải ảnh (giây)',
    description: 'Thời gian hiệu lực tính bằng giây của liên kết xem ảnh có chữ ký.',
    hint: 'Số nguyên từ 1 đến 3600.',
  },
  reveal_signed_url_ttl_seconds: {
    label: 'Thời hạn URL xem thông tin nhạy cảm (giây)',
    description: 'Thời gian hiệu lực tính bằng giây của liên kết xem thông tin nhạy cảm.',
    hint: 'Số nguyên từ 1 đến 600.',
  },
  unattached_upload_ttl_hours: {
    label: 'Thời hạn giữ ảnh chưa gắn phản ánh (giờ)',
    description: 'Số giờ giữ ảnh tạm trước khi tác vụ dọn dẹp xóa bỏ.',
    hint: 'Số nguyên từ 1 đến 720.',
  },
  job_batch_limit: {
    label: 'Số bản ghi mỗi lượt chạy tác vụ nền',
    description: 'Giới hạn kích thước lô xử lý của các tác vụ nền định kỳ.',
    hint: 'Số nguyên từ 1 đến 1000.',
  },
  hidden_data_retention_days: {
    label: 'Thời hạn giữ dữ liệu ẩn trước khi xóa (ngày)',
    description: 'Số ngày giữ dữ liệu chi tiết của phản ánh bị từ chối và ảnh bị loại trước khi xóa vĩnh viễn.',
    hint: 'Số nguyên từ 1 đến 3650.',
  },
  retention_years: {
    label: 'Thời hạn lưu trữ dữ liệu (năm)',
    description: 'Số năm lưu trữ hồ sơ phản ánh trước khi hết hạn lưu trữ.',
    hint: 'Số nguyên từ 1 đến 20.',
  },
  login_rate_limit_per_minute: {
    label: 'Giới hạn đăng nhập mỗi phút',
    description: 'Số lần thử đăng nhập tối đa trong một phút.',
    hint: 'Số nguyên từ 1 đến 1000.',
  },
  mini_app_session_ttl_days: {
    label: 'Thời hạn phiên đăng nhập Mini App (ngày)',
    description: 'Số ngày duy trì phiên đăng nhập của Người dân trên Zalo Mini App.',
    hint: 'Số nguyên từ 1 đến 365.',
  },
  holidays: {
    label: 'Danh sách ngày nghỉ lễ',
    description: 'Mảng JSON các ngày nghỉ lễ theo chuẩn ISO yyyy-MM-dd.',
    hint: 'Mảng JSON ngày ISO yyyy-MM-dd, không được trùng với ngày làm bù.',
    multiline: true,
  },
  compensatory_workdays: {
    label: 'Danh sách ngày làm bù',
    description: 'Mảng JSON các ngày làm bù theo chuẩn ISO yyyy-MM-dd.',
    hint: 'Mảng JSON ngày ISO yyyy-MM-dd, không được trùng với ngày nghỉ lễ.',
    multiline: true,
  },
  consent_text: {
    label: 'Nội dung đồng ý xử lý dữ liệu cá nhân',
    description: 'Nội dung hiển thị cho Người dân trước khi gửi phản ánh.',
    hint: 'Chuỗi không rỗng. Khi thay đổi, hệ thống tự tăng consent_version lên +1.',
    multiline: true,
  },
  consent_version: {
    label: 'Phiên bản đồng ý xử lý dữ liệu',
    description: 'Hệ thống tự tăng +1 mỗi khi consent_text thay đổi (chỉ đọc).',
    hint: 'Không chỉnh sửa trực tiếp.',
  },
};

export function isReadOnlySettingKey(key: string): boolean {
  return key === 'consent_version';
}

export function formatSettingUpdatedAt(isoTimestamp: string): string {
  const parsed = new Date(isoTimestamp);
  if (Number.isNaN(parsed.getTime())) {
    return isoTimestamp;
  }
  return new Intl.DateTimeFormat('vi-VN', {
    dateStyle: 'short',
    timeStyle: 'medium',
    timeZone: 'Asia/Ho_Chi_Minh',
  }).format(parsed);
}

export async function fetchAdminSettings(): Promise<AdminSettingItemResponse[]> {
  const response = unwrapApiResponse(await listAdminSettingsRequest());
  return response.items;
}

export async function updateAdminSetting(
  key: string,
  payload: AdminUpdateSettingRequest,
): Promise<AdminSettingItemResponse> {
  return unwrapApiResponse(await updateAdminSettingRequest(key, payload));
}
