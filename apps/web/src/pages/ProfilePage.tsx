import { useEffect, useRef, useState, type ChangeEvent } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert,
  Avatar,
  Button,
  Form,
  Input,
  Space,
  Spin,
  Typography,
} from 'antd';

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

interface ProfileFormValues {
  fullName: string;
  yearOfBirth?: string;
  phone?: string;
  email?: string;
}

type ProfileFormField = keyof ProfileFormValues;

const MIN_YEAR_OF_BIRTH = 1900;
const MAX_PHONE_LENGTH = 20;
const MAX_EMAIL_LENGTH = 254;
const PHONE_PATTERN = /^\+?[0-9][0-9\s\-().]*$/;
const EMAIL_PATTERN =
  /^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$/;

function currentYearInHoChiMinh(): number {
  const formatted = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Ho_Chi_Minh',
    year: 'numeric',
  }).format(new Date());
  const parsed = Number.parseInt(formatted, 10);
  return Number.isFinite(parsed) ? parsed : new Date().getUTCFullYear();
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
  const editedFieldsRef = useRef<Set<ProfileFormField>>(new Set());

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
    if (!me || editedFieldsRef.current.size > 0) {
      return;
    }
    form.setFieldsValue({
      fullName: me.fullName ?? '',
      yearOfBirth: me.yearOfBirth != null ? String(me.yearOfBirth) : '',
      phone: me.phone ?? '',
      email: me.email ?? '',
    });
  }, [me, form]);

  async function syncMe(updated: MeProfile) {
    await queryClient.cancelQueries({ queryKey: ['me'] });
    queryClient.setQueryData<MeProfile>(['me'], updated);
  }

  async function handleSaveProfile(values: ProfileFormValues) {
    if (profileBusy) {
      return;
    }
    setSavingProfile(true);
    setProfileError(null);
    setProfileSuccess(null);

    const rawYear = (values.yearOfBirth ?? '').trim();
    const rawPhone = (values.phone ?? '').trim();
    const rawEmail = (values.email ?? '').trim();

    const payload: UpdateMePayload = {};
    if (editedFieldsRef.current.has('fullName')) {
      payload.fullName = values.fullName.trim();
    }
    if (editedFieldsRef.current.has('yearOfBirth')) {
      payload.yearOfBirth = rawYear ? Number.parseInt(rawYear, 10) : null;
    }
    if (editedFieldsRef.current.has('phone')) {
      payload.phone = rawPhone || null;
    }
    if (editedFieldsRef.current.has('email')) {
      payload.email = rawEmail || null;
    }

    try {
      const updated = await updateMe(payload);
      await syncMe(updated);
      editedFieldsRef.current.clear();
      form.setFieldsValue({
        fullName: updated.fullName ?? '',
        yearOfBirth: updated.yearOfBirth != null ? String(updated.yearOfBirth) : '',
        phone: updated.phone ?? '',
        email: updated.email ?? '',
      });
      setProfileSuccess('Đã cập nhật hồ sơ.');
    } catch (error: unknown) {
      if (error instanceof ApiRequestError && error.apiError?.fields?.length) {
        const knownFields = new Set<ProfileFormField>([
          'fullName',
          'yearOfBirth',
          'phone',
          'email',
        ]);
        const mapped: Array<{ name: ProfileFormField; errors: string[] }> = [];
        const extras: string[] = [];
        for (const item of error.apiError.fields) {
          if (knownFields.has(item.field as ProfileFormField)) {
            mapped.push({
              name: item.field as ProfileFormField,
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
      await syncMe(updated);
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
      await syncMe(updated);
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

  if (!me) {
    return (
      <div className="profile-page">
        <ApiErrorPanel error={meQuery.error} />
        <div>
          <Button onClick={() => void meQuery.refetch()}>Thử lại</Button>
        </div>
      </div>
    );
  }

  const currentYear = currentYearInHoChiMinh();

  return (
    <div className="profile-page">
      {meQuery.isError ? (
        <Alert
          type="warning"
          showIcon
          title="Không tải được dữ liệu hồ sơ mới nhất. Đang hiển thị bản lưu gần đây."
          action={
            <Button
              size="small"
              onClick={() => {
                void meQuery.refetch();
              }}
            >
              Thử lại
            </Button>
          }
          className="profile-alert"
        />
      ) : null}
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
          onValuesChange={(changedValues: Partial<ProfileFormValues>) => {
            for (const key of Object.keys(changedValues) as ProfileFormField[]) {
              editedFieldsRef.current.add(key);
            }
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
                  if (!editedFieldsRef.current.has('fullName')) {
                    return Promise.resolve();
                  }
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
            name="yearOfBirth"
            label="Năm sinh"
            rules={[
              {
                validator: (_, value: string | undefined) => {
                  const trimmed = (value ?? '').trim();
                  if (!trimmed) {
                    return Promise.resolve();
                  }
                  if (!/^\d{4}$/.test(trimmed)) {
                    return Promise.reject(
                      new Error(
                        `Năm sinh phải là số nguyên từ ${MIN_YEAR_OF_BIRTH} đến ${currentYear}.`,
                      ),
                    );
                  }
                  const parsed = Number.parseInt(trimmed, 10);
                  if (parsed < MIN_YEAR_OF_BIRTH || parsed > currentYear) {
                    return Promise.reject(
                      new Error(
                        `Năm sinh phải từ ${MIN_YEAR_OF_BIRTH} đến ${currentYear}.`,
                      ),
                    );
                  }
                  return Promise.resolve();
                },
              },
            ]}
          >
            <Input inputMode="numeric" maxLength={4} placeholder="Ví dụ: 1990" />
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
