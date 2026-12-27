import { useEffect, useRef, useState, type ChangeEvent } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert,
  Avatar,
  Button,
  DatePicker,
  Form,
  Input,
  Space,
  Spin,
  Typography,
} from 'antd';
import dayjs, { type Dayjs } from 'dayjs';
import 'dayjs/locale/vi';
import customParseFormat from 'dayjs/plugin/customParseFormat';

import { STAFF_ROLE_LABELS } from '../api/adminUsers';
import {
  deleteMyAvatar,
  fetchMe,
  updateMe,
  uploadMyAvatar,
  type MeProfile,
  type UpdateMePayload,
} from '../api/auth';
import { ApiNetworkError, ApiRequestError } from '../api/errors';
import { ApiErrorPanel } from '../components/ApiErrorPanel';
import { ChangePasswordForm } from '../components/ChangePasswordForm';
import { initialsOf } from '../utils/initials';

dayjs.extend(customParseFormat);
dayjs.locale('vi');

interface ProfileFormValues {
  fullName: string;
  dateOfBirth?: Dayjs | null;
  phone?: string;
  email?: string;
}

type ProfileFormField = keyof ProfileFormValues;

const MIN_YEAR_OF_BIRTH = 1900;
const MIN_DATE_OF_BIRTH = dayjs(`${MIN_YEAR_OF_BIRTH}-01-01`, 'YYYY-MM-DD', true);
const MAX_PHONE_LENGTH = 20;
const MAX_EMAIL_LENGTH = 254;
const PHONE_PATTERN = /^\+?[0-9][0-9\s\-().]*$/;
const EMAIL_PATTERN =
  /^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$/;

function todayInHoChiMinh(): Dayjs {
  const formatted = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Ho_Chi_Minh',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).format(new Date());
  const parsed = dayjs(formatted, 'YYYY-MM-DD', true);
  return parsed.isValid() ? parsed.startOf('day') : dayjs().startOf('day');
}

function parseDateOfBirth(value: string | null | undefined): Dayjs | null {
  if (!value) {
    return null;
  }
  const parsed = dayjs(value, 'YYYY-MM-DD', true);
  return parsed.isValid() ? parsed : null;
}

function resolveErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof ApiRequestError) {
    return error.apiError?.message?.trim() || error.message.trim() || fallback;
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return fallback;
}

export function ProfilePage() {
  const queryClient = useQueryClient();
  const [form] = Form.useForm<ProfileFormValues>();
  const fileInputRef = useRef<HTMLInputElement>(null);
  const isDirtyRef = useRef(false);

  const meQuery = useQuery({
    queryKey: ['me'],
    queryFn: fetchMe,
  });

  const [savingProfile, setSavingProfile] = useState(false);
  const [profileError, setProfileError] = useState<string | null>(null);
  const [profileSuccess, setProfileSuccess] = useState<string | null>(null);

  const [avatarBusy, setAvatarBusy] = useState(false);
  const [avatarError, setAvatarError] = useState<string | null>(null);
  const [avatarSuccess, setAvatarSuccess] = useState<string | null>(null);

  const [passwordSuccess, setPasswordSuccess] = useState<string | null>(null);

  const me = meQuery.data;
  const profileBusy = savingProfile || avatarBusy;

  useEffect(() => {
    if (!me || isDirtyRef.current) {
      return;
    }
    form.setFieldsValue({
      fullName: me.fullName ?? '',
      dateOfBirth: parseDateOfBirth(me.dateOfBirth),
      phone: me.phone ?? '',
      email: me.email ?? '',
    });
  }, [me, form]);

  function syncMe(updated: MeProfile) {
    queryClient.setQueryData<MeProfile>(['me'], updated);
  }

  async function handleSaveProfile(values: ProfileFormValues) {
    if (profileBusy) {
      return;
    }
    setSavingProfile(true);
    setProfileError(null);
    setProfileSuccess(null);

    const formattedDate = values.dateOfBirth ? values.dateOfBirth.format('YYYY-MM-DD') : null;
    const rawPhone = (values.phone ?? '').trim();
    const rawEmail = (values.email ?? '').trim();

    const payload: UpdateMePayload = {
      fullName: values.fullName.trim(),
      phone: rawPhone || null,
      email: rawEmail || null,
    };
    if (formattedDate !== null) {
      payload.dateOfBirth = formattedDate;
    } else if (me?.dateOfBirth != null) {
      payload.dateOfBirth = null;
    }

    try {
      const updated = await updateMe(payload);
      isDirtyRef.current = false;
      syncMe(updated);
      form.setFieldsValue({
        fullName: updated.fullName ?? '',
        dateOfBirth: parseDateOfBirth(updated.dateOfBirth),
        phone: updated.phone ?? '',
        email: updated.email ?? '',
      });
      setProfileSuccess('Đã cập nhật hồ sơ.');
    } catch (error: unknown) {
      if (error instanceof ApiRequestError && error.apiError?.fields?.length) {
        const knownFields = new Set<ProfileFormField>([
          'fullName',
          'dateOfBirth',
          'phone',
          'email',
        ]);
        const mapped: Array<{ name: ProfileFormField; errors: string[] }> = [];
        const extras: string[] = [];
        for (const item of error.apiError.fields) {
          const targetField =
            item.field === 'yearOfBirth' ? 'dateOfBirth' : item.field;
          if (knownFields.has(targetField as ProfileFormField)) {
            mapped.push({
              name: targetField as ProfileFormField,
              errors: [item.message],
            });
          } else {
            extras.push(item.message);
          }
        }
        if (mapped.length > 0) {
          form.setFields(mapped);
        }
        if (extras.length > 0 || mapped.length === 0) {
          setProfileError(
            extras[0] ??
              resolveErrorMessage(error, 'Không thể cập nhật hồ sơ. Vui lòng thử lại.'),
          );
        }
      } else {
        setProfileError(
          resolveErrorMessage(error, 'Không thể cập nhật hồ sơ. Vui lòng thử lại.'),
        );
      }
    } finally {
      setSavingProfile(false);
    }
  }

  async function handleAvatarFileChange(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    event.target.value = '';
    if (!file || profileBusy) {
      return;
    }
    setAvatarBusy(true);
    setAvatarError(null);
    setAvatarSuccess(null);
    try {
      const updated = await uploadMyAvatar(file);
      syncMe(updated);
      setAvatarSuccess('Đã cập nhật ảnh đại diện.');
    } catch (error: unknown) {
      const fieldMessage =
        error instanceof ApiRequestError
          ? error.apiError?.fields?.[0]?.message
          : undefined;
      setAvatarError(
        fieldMessage ||
          resolveErrorMessage(error, 'Không thể tải ảnh đại diện. Vui lòng thử lại.'),
      );
    } finally {
      setAvatarBusy(false);
    }
  }

  async function handleDeleteAvatar() {
    if (profileBusy) {
      return;
    }
    setAvatarBusy(true);
    setAvatarError(null);
    setAvatarSuccess(null);
    try {
      const updated = await deleteMyAvatar();
      syncMe(updated);
      setAvatarSuccess('Đã xóa ảnh đại diện.');
    } catch (error: unknown) {
      const fieldMessage =
        error instanceof ApiRequestError
          ? error.apiError?.fields?.[0]?.message
          : undefined;
      setAvatarError(
        fieldMessage ||
          resolveErrorMessage(error, 'Không thể xóa ảnh đại diện. Vui lòng thử lại.'),
      );
    } finally {
      setAvatarBusy(false);
    }
  }

  if (meQuery.isPending) {
    return (
      <div className="profile-loading" aria-label="Đang tải hồ sơ">
        <Spin size="large" />
      </div>
    );
  }

  if (meQuery.isError || !me) {
    return (
      <div className="profile-page">
        <ApiErrorPanel error={meQuery.error} />
        <div>
          <Button onClick={() => void meQuery.refetch()}>Thử lại</Button>
        </div>
      </div>
    );
  }

  const today = todayInHoChiMinh();
  const legacyBirthYearHint =
    !me.dateOfBirth && me.yearOfBirth != null
      ? `Năm sinh hiện tại: ${me.yearOfBirth}. Chọn ngày/tháng/năm để cập nhật.`
      : undefined;

  return (
    <div className="profile-page">
      <section
        className="profile-section profile-avatar-section"
        aria-labelledby="profile-avatar-heading"
      >
        <Typography.Title
          id="profile-avatar-heading"
          level={2}
          className="profile-section-heading"
        >
          Ảnh đại diện
        </Typography.Title>
        <div className="profile-avatar-row">
          <Avatar
            size={64}
            src={me.avatarUrl ?? undefined}
            alt={me.fullName ?? me.username ?? 'Ảnh đại diện'}
          >
            {initialsOf(me.fullName, me.username)}
          </Avatar>
          <Space wrap size={8}>
            <input
              ref={fileInputRef}
              type="file"
              accept="image/png,image/jpeg"
              className="profile-avatar-input"
              aria-label="Chọn ảnh đại diện"
              disabled={profileBusy}
              onChange={(event) => {
                void handleAvatarFileChange(event);
              }}
            />
            <Button
              className="profile-secondary-btn"
              loading={avatarBusy}
              disabled={profileBusy}
              onClick={() => fileInputRef.current?.click()}
            >
              Đổi ảnh đại diện
            </Button>
            {me.avatarUrl ? (
              <Button
                danger
                disabled={profileBusy}
                onClick={() => {
                  void handleDeleteAvatar();
                }}
              >
                Xóa ảnh
              </Button>
            ) : null}
          </Space>
        </div>
        <Typography.Text type="secondary" className="profile-avatar-hint">
          Hỗ trợ PNG hoặc JPEG. Hệ thống tự xóa siêu dữ liệu ảnh (EXIF).
        </Typography.Text>
        {avatarError ? (
          <Alert
            type="error"
            showIcon
            title={avatarError}
            className="profile-alert"
          />
        ) : null}
        {avatarSuccess ? (
          <Alert
            type="success"
            showIcon
            title={avatarSuccess}
            className="profile-alert"
          />
        ) : null}
      </section>

      <section className="profile-section" aria-labelledby="profile-account-heading">
        <Typography.Title
          id="profile-account-heading"
          level={2}
          className="profile-section-heading"
        >
          Tài khoản
        </Typography.Title>

        {profileError ? (
          <Alert
            type="error"
            showIcon
            title={profileError}
            className="profile-alert"
          />
        ) : null}
        {profileSuccess ? (
          <Alert
            type="success"
            showIcon
            title={profileSuccess}
            className="profile-alert"
          />
        ) : null}

        <Form
          form={form}
          layout="vertical"
          requiredMark={false}
          className="profile-form"
          disabled={profileBusy}
          onValuesChange={() => {
            isDirtyRef.current = true;
          }}
          onFinish={(values) => {
            void handleSaveProfile(values);
          }}
        >
          <Form.Item
            name="fullName"
            label="Họ tên"
            rules={[
              {
                validator: (_, value: string | undefined) => {
                  const trimmed = (value ?? '').trim();
                  if (!trimmed) {
                    return Promise.reject(new Error('Vui lòng nhập họ tên.'));
                  }
                  if (trimmed.length > 120) {
                    return Promise.reject(new Error('Họ tên tối đa 120 ký tự.'));
                  }
                  return Promise.resolve();
                },
              },
            ]}
          >
            <Input maxLength={120} autoComplete="name" />
          </Form.Item>

          <Form.Item
            name="dateOfBirth"
            label="Ngày sinh"
            extra={legacyBirthYearHint}
            rules={[
              {
                validator: (_, value: Dayjs | null | undefined) => {
                  if (!value) {
                    return Promise.resolve();
                  }
                  if (
                    !value.isValid() ||
                    value.isBefore(MIN_DATE_OF_BIRTH, 'day') ||
                    value.isAfter(today, 'day')
                  ) {
                    return Promise.reject(
                      new Error(
                        `Ngày sinh phải từ 01/01/${MIN_YEAR_OF_BIRTH} đến ${today.format('DD/MM/YYYY')}.`,
                      ),
                    );
                  }
                  return Promise.resolve();
                },
              },
            ]}
          >
            <DatePicker
              format="DD/MM/YYYY"
              allowClear
              placeholder="Chọn ngày/tháng/năm"
              style={{ width: '100%' }}
              disabledDate={(date) =>
                date.isBefore(MIN_DATE_OF_BIRTH, 'day') || date.isAfter(today, 'day')
              }
            />
          </Form.Item>

          <Form.Item
            name="phone"
            label="Số điện thoại"
            rules={[
              {
                validator: (_, value: string | undefined) => {
                  const trimmed = (value ?? '').trim();
                  if (!trimmed) {
                    return Promise.resolve();
                  }
                  const digitCount = (trimmed.match(/\d/g) ?? []).length;
                  if (
                    trimmed.length > MAX_PHONE_LENGTH ||
                    !PHONE_PATTERN.test(trimmed) ||
                    digitCount < 7 ||
                    digitCount > 15
                  ) {
                    return Promise.reject(
                      new Error('Số điện thoại không hợp lệ (tối đa 20 ký tự).'),
                    );
                  }
                  return Promise.resolve();
                },
              },
            ]}
          >
            <Input
              maxLength={MAX_PHONE_LENGTH}
              autoComplete="tel"
              placeholder="Ví dụ: 0901234567"
            />
          </Form.Item>

          <Form.Item
            name="email"
            label="Email"
            rules={[
              {
                validator: (_, value: string | undefined) => {
                  const trimmed = (value ?? '').trim();
                  if (!trimmed) {
                    return Promise.resolve();
                  }
                  const localPart = trimmed.split('@')[0] ?? '';
                  if (
                    trimmed.length > MAX_EMAIL_LENGTH ||
                    localPart.startsWith('.') ||
                    localPart.endsWith('.') ||
                    localPart.includes('..') ||
                    !EMAIL_PATTERN.test(trimmed)
                  ) {
                    return Promise.reject(
                      new Error('Email không hợp lệ (tối đa 254 ký tự).'),
                    );
                  }
                  return Promise.resolve();
                },
              },
            ]}
          >
            <Input
              maxLength={MAX_EMAIL_LENGTH}
              autoComplete="email"
              placeholder="Ví dụ: canbo@hoaxuan.gov.vn"
            />
          </Form.Item>

          <Button
            className="profile-save-btn"
            htmlType="submit"
            loading={savingProfile}
            disabled={profileBusy}
          >
            Lưu hồ sơ
          </Button>
        </Form>

        <dl className="profile-readonly-grid">
          <dt>Tên đăng nhập</dt>
          <dd>{me.username ?? '—'}</dd>
          <dt>Vai trò</dt>
          <dd>{STAFF_ROLE_LABELS[me.role] ?? me.role}</dd>
          {me.role === 'TASK_ASSIGNEE' || me.unitName ? (
            <>
              <dt>Đơn vị xử lý</dt>
              <dd>{me.unitName ?? '—'}</dd>
            </>
          ) : null}
          <dt>Chức vụ</dt>
          <dd>{me.position ?? '—'}</dd>
        </dl>
        <Typography.Text type="secondary" className="profile-readonly-note">
          Tên đăng nhập, vai trò, phòng ban và chức vụ do Admin quản lý.
        </Typography.Text>
      </section>

      <section className="profile-section" aria-labelledby="profile-password-heading">
        <Typography.Title
          id="profile-password-heading"
          level={2}
          className="profile-section-heading"
        >
          Đổi mật khẩu
        </Typography.Title>
        {passwordSuccess ? (
          <Alert
            type="success"
            showIcon
            title={passwordSuccess}
            className="profile-alert"
          />
        ) : null}
        <div className="profile-password-form">
          <ChangePasswordForm
            idPrefix="profile"
            clearOnSuccess
            onSubmittingChange={(busy) => {
              if (busy) {
                setPasswordSuccess(null);
              }
            }}
            onSuccess={() => {
              setPasswordSuccess('Đã đổi mật khẩu.');
            }}
          />
        </div>
      </section>
    </div>
  );
}
