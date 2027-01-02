import { useEffect, useRef, useState } from 'react';
import { Alert, Avatar, Button, Descriptions, Form, Input, Modal, Select, Typography } from 'antd';

import {
  STAFF_ROLE_OPTIONS,
  createAdminUser,
  updateAdminUser,
  type AdminUnitOptionResponse,
  type AdminUpdateUserPayload,
  type AdminUserProfile,
  type StaffRole,
} from '../api/adminUsers';
import { ApiNetworkError, ApiRequestError } from '../api/errors';
import { initialsOf } from '../utils/initials';

interface AdminUserModalProps {
  open: boolean;
  mode: 'create' | 'edit';
  user: AdminUserProfile | null;
  units: AdminUnitOptionResponse[];
  unitsLoading?: boolean;
  unitsError?: boolean;
  onCancel: () => void;
  onSuccess: (saved: AdminUserProfile, mode: 'create' | 'edit') => void | Promise<void>;
}

interface AdminUserFormValues {
  username: string;
  fullName: string;
  role: StaffRole;
  unitId?: string;
  position?: string;
  initialPassword: string;
}

type AdminUserFormField = keyof AdminUserFormValues;

const USERNAME_PATTERN = /^[a-zA-Z0-9._-]+$/;
const MIN_PASSWORD_LENGTH = 8;

function resolveGeneralSubmitError(error: unknown): string {
  if (error instanceof ApiRequestError) {
    const apiMessage = error.apiError?.message?.trim();
    return apiMessage || error.message.trim() || 'Không thể lưu tài khoản. Vui lòng thử lại.';
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return 'Không thể lưu tài khoản. Vui lòng thử lại.';
}

export function AdminUserModal({
  open,
  mode,
  user,
  units,
  unitsLoading = false,
  unitsError = false,
  onCancel,
  onSuccess,
}: AdminUserModalProps) {
  const [form] = Form.useForm<AdminUserFormValues>();
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const submittingRef = useRef(false);
  const editedFieldsRef = useRef<Set<AdminUserFormField>>(new Set());

  const isEdit = mode === 'edit';
  const watchedRole = Form.useWatch('role', form);
  const effectiveRole = isEdit ? user?.role : watchedRole;
  const requiresUnit = effectiveRole === 'TASK_ASSIGNEE';

  const hasAssignedUnitInList =
    !isEdit || !user?.unitId || units.some((unit) => unit.id === user.unitId);
  const isAssignedUnitUnavailable =
    isEdit && Boolean(user?.unitId) && !unitsLoading && !unitsError && !hasAssignedUnitInList;

  const unitOptions = [
    ...units.map((unit) => ({
      value: unit.id,
      label: unit.name,
      disabled: false,
    })),
    ...(isEdit && user?.unitId && !hasAssignedUnitInList
      ? [
          {
            value: user.unitId,
            label: isAssignedUnitUnavailable
              ? `${user.unitName ?? user.unitId} (đã ẩn / không khả dụng)`
              : (user.unitName ?? user.unitId),
            disabled: isAssignedUnitUnavailable,
          },
        ]
      : []),
  ];

  useEffect(() => {
    if (!open) {
      form.resetFields();
      submittingRef.current = false;
      editedFieldsRef.current.clear();
      setSubmitError(null);
      setSubmitting(false);
      return;
    }
    submittingRef.current = false;
    editedFieldsRef.current.clear();
    setSubmitError(null);
    form.resetFields();
    if (isEdit && user) {
      form.setFieldsValue({
        username: user.username ?? '',
        fullName: user.fullName ?? '',
        role: (user.role === 'RESIDENT' ? 'WARD_OFFICER' : user.role) as StaffRole,
        unitId: user.unitId ?? undefined,
        position: user.position ?? '',
        initialPassword: '',
      });
    } else {
      form.setFieldsValue({
        username: '',
        fullName: '',
        role: 'WARD_OFFICER',
        unitId: undefined,
        position: '',
        initialPassword: '',
      });
    }
  }, [open, isEdit, user, form]);

  async function handleFinish(values: AdminUserFormValues) {
    if (submittingRef.current) {
      return;
    }
    submittingRef.current = true;
    setSubmitting(true);
    setSubmitError(null);

    const normalizedPosition = values.position?.trim() || null;

    try {
      let saved: AdminUserProfile;
      if (isEdit && user) {
        const payload: AdminUpdateUserPayload = {};
        if (editedFieldsRef.current.has('fullName')) {
          payload.fullName = values.fullName.trim();
        }
        if (user.role === 'TASK_ASSIGNEE' && editedFieldsRef.current.has('unitId')) {
          payload.unitId = values.unitId ?? null;
        }
        if (editedFieldsRef.current.has('position')) {
          payload.position = normalizedPosition;
        }
        saved = await updateAdminUser(user.id, payload);
      } else {
        saved = await createAdminUser({
          username: values.username.trim(),
          fullName: values.fullName.trim(),
          role: values.role,
          unitId: values.role === 'TASK_ASSIGNEE' ? (values.unitId ?? null) : null,
          position: normalizedPosition,
          initialPassword: values.initialPassword,
        });
      }
      await onSuccess(saved, mode);
    } catch (error: unknown) {
      if (error instanceof ApiRequestError && error.apiError?.fields?.length) {
        const visibleFields = new Set<AdminUserFormField>(
          isEdit
            ? ['fullName', 'position', ...(requiresUnit ? (['unitId'] as const) : [])]
            : [
                'fullName',
                'username',
                'role',
                'position',
                'initialPassword',
                ...(requiresUnit ? (['unitId'] as const) : []),
              ],
        );

        const mappedErrors: Array<{ name: AdminUserFormField; errors: string[] }> = [];
        const unmountedMessages: string[] = [];

        for (const item of error.apiError.fields) {
          if (visibleFields.has(item.field as AdminUserFormField)) {
            mappedErrors.push({
              name: item.field as AdminUserFormField,
              errors: [item.message],
            });
          } else {
            unmountedMessages.push(item.message);
          }
        }

        if (mappedErrors.length > 0) {
          form.setFields(mappedErrors);
        }
        if (unmountedMessages.length > 0 || mappedErrors.length === 0) {
          setSubmitError(unmountedMessages[0] ?? resolveGeneralSubmitError(error));
        }
      } else {
        setSubmitError(resolveGeneralSubmitError(error));
      }
    } finally {
      submittingRef.current = false;
      setSubmitting(false);
    }
  }

  return (
    <Modal
      open={open}
      title={isEdit ? 'Sửa tài khoản' : 'Tạo tài khoản cán bộ'}
      onCancel={submitting ? undefined : onCancel}
      destroyOnHidden
      maskClosable={false}
      closable={!submitting}
      footer={
        <div className="admin-user-modal-footer">
          <Button onClick={onCancel} disabled={submitting}>
            Hủy
          </Button>
          <Button
            type="primary"
            htmlType="submit"
            form="admin-user-form"
            loading={submitting}
          >
            {isEdit ? 'Lưu' : 'Tạo tài khoản'}
          </Button>
        </div>
      }
    >
      {submitError ? (
        <Alert
          type="error"
          showIcon
          title={submitError}
          className="admin-user-modal-alert"
        />
      ) : null}

      {requiresUnit && unitsError ? (
        <Alert
          type="error"
          showIcon
          title={
            isEdit && user?.unitId
              ? 'Không tải được danh sách Đơn vị xử lý. Bạn vẫn có thể lưu họ và tên với đơn vị hiện tại, hoặc thử tải lại đơn vị để thay đổi.'
              : 'Không tải được danh sách Đơn vị xử lý. Vui lòng thử tải lại trước khi lưu.'
          }
          className="admin-user-modal-alert"
        />
      ) : null}

      <Form
        id="admin-user-form"
        form={form}
        layout="vertical"
        onValuesChange={(changedValues: Partial<AdminUserFormValues>) => {
          for (const key of Object.keys(changedValues) as AdminUserFormField[]) {
            editedFieldsRef.current.add(key);
          }
          if ('role' in changedValues && changedValues.role !== 'TASK_ASSIGNEE') {
            form.setFieldValue('unitId', undefined);
          }
        }}
        onFinish={(values) => {
          void handleFinish(values);
        }}
      >
        <Form.Item
          name="fullName"
          label="Họ và tên"
          required
          rules={[
            {
              validator: (_, value: string | undefined) => {
                const trimmed = (value ?? '').trim();
                if (!trimmed) {
                  return Promise.reject(new Error('Vui lòng nhập họ và tên.'));
                }
                if (trimmed.length > 120) {
                  return Promise.reject(new Error('Họ và tên tối đa 120 ký tự.'));
                }
                return Promise.resolve();
              },
            },
          ]}
        >
          <Input placeholder="Nhập họ và tên cán bộ" autoComplete="name" />
        </Form.Item>

        <Form.Item
          name="username"
          label="Tên đăng nhập"
          required={!isEdit}
          extra={isEdit ? 'Tên đăng nhập không đổi được.' : undefined}
          rules={
            isEdit
              ? undefined
              : [
                  {
                    validator: (_, value: string | undefined) => {
                      const trimmed = (value ?? '').trim();
                      if (!trimmed) {
                        return Promise.reject(new Error('Vui lòng nhập tên đăng nhập.'));
                      }
                      if (trimmed.length < 3 || trimmed.length > 50) {
                        return Promise.reject(
                          new Error('Tên đăng nhập phải từ 3 đến 50 ký tự.'),
                        );
                      }
                      if (!USERNAME_PATTERN.test(trimmed)) {
                        return Promise.reject(
                          new Error(
                            'Tên đăng nhập chỉ được chứa chữ cái không dấu, chữ số, dấu chấm, gạch dưới và gạch ngang.',
                          ),
                        );
                      }
                      return Promise.resolve();
                    },
                  },
                ]
          }
        >
          <Input
            placeholder="Ví dụ: cb.phuong1"
            readOnly={isEdit}
            aria-readonly={isEdit || undefined}
            autoComplete="off"
          />
        </Form.Item>

        <Form.Item
          name="role"
          label="Vai trò"
          required={!isEdit}
          rules={
            isEdit
              ? undefined
              : [{ required: true, message: 'Vui lòng chọn vai trò.' }]
          }
        >
          <Select
            disabled={isEdit}
            placeholder="Chọn vai trò"
            options={STAFF_ROLE_OPTIONS.map((option) => ({
              value: option.value,
              label: option.label,
            }))}
          />
        </Form.Item>

        {requiresUnit ? (
          <Form.Item
            name="unitId"
            label="Đơn vị xử lý"
            required
            extra={
              isAssignedUnitUnavailable
                ? 'Đơn vị xử lý hiện tại đã bị ẩn hoặc không khả dụng. Bạn có thể giữ nguyên để sửa họ tên hoặc chọn đơn vị mới.'
                : undefined
            }
            rules={[
              {
                validator: (_, value: string | undefined) => {
                  if (!value) {
                    if (unitsError) {
                      return Promise.reject(
                        new Error(
                          'Không tải được danh sách Đơn vị xử lý. Vui lòng thử tải lại trước khi lưu.',
                        ),
                      );
                    }
                    return Promise.reject(new Error('Vui lòng chọn Đơn vị xử lý.'));
                  }
                  if (isEdit && Boolean(user?.unitId) && value === user?.unitId) {
                    return Promise.resolve();
                  }
                  if (unitsError) {
                    return Promise.reject(
                      new Error(
                        'Không tải được danh sách Đơn vị xử lý. Vui lòng thử tải lại trước khi lưu.',
                      ),
                    );
                  }
                  if (!unitsLoading && !units.some((unit) => unit.id === value)) {
                    return Promise.reject(
                      new Error(
                        'Đơn vị xử lý hiện tại đã bị ẩn hoặc không khả dụng. Vui lòng chọn đơn vị mới.',
                      ),
                    );
                  }
                  return Promise.resolve();
                },
              },
            ]}
          >
            <Select
              placeholder="Chọn Đơn vị xử lý trong hệ thống"
              loading={unitsLoading}
              options={unitOptions}
            />
          </Form.Item>
        ) : null}

        <Form.Item
          name="position"
          label="Chức vụ"
          rules={[
            {
              validator: (_, value: string | undefined) => {
                if ((value ?? '').trim().length > 120) {
                  return Promise.reject(new Error('Chức vụ tối đa 120 ký tự.'));
                }
                return Promise.resolve();
              },
            },
          ]}
        >
          <Input placeholder="Ví dụ: Chuyên viên địa chính" maxLength={120} />
        </Form.Item>

        {isEdit && user ? (
          <div className="admin-user-readonly-section">
            <div className="admin-user-readonly-header">
              <Avatar
                size={40}
                src={user.avatarUrl ?? undefined}
                alt={user.fullName ?? user.username ?? 'Ảnh đại diện'}
              >
                {initialsOf(user.fullName, user.username)}
              </Avatar>
              <Typography.Text type="secondary">
                Hồ sơ cá nhân do cán bộ tự cập nhật (chỉ xem).
              </Typography.Text>
            </div>
            <Descriptions
              size="small"
              column={1}
              items={[
                {
                  key: 'yearOfBirth',
                  label: 'Năm sinh',
                  children: user.yearOfBirth != null ? String(user.yearOfBirth) : '—',
                },
                {
                  key: 'phone',
                  label: 'Số điện thoại',
                  children: user.phone ?? '—',
                },
                {
                  key: 'email',
                  label: 'Email',
                  children: user.email ?? '—',
                },
              ]}
            />
          </div>
        ) : null}

        {!isEdit ? (
          <Form.Item
            name="initialPassword"
            label="Mật khẩu ban đầu"
            required
            extra="Tối thiểu 8 ký tự. Tài khoản sẽ phải đổi mật khẩu ở lần đăng nhập đầu tiên."
            rules={[
              {
                validator: (_, value: string | undefined) => {
                  if (!value || !value.trim()) {
                    return Promise.reject(new Error('Vui lòng nhập mật khẩu ban đầu.'));
                  }
                  if (value.length < MIN_PASSWORD_LENGTH) {
                    return Promise.reject(
                      new Error(
                        `Mật khẩu ban đầu phải có tối thiểu ${MIN_PASSWORD_LENGTH} ký tự.`,
                      ),
                    );
                  }
                  if (value.length > 256) {
                    return Promise.reject(new Error('Mật khẩu ban đầu tối đa 256 ký tự.'));
                  }
                  return Promise.resolve();
                },
              },
            ]}
          >
            <Input.Password
              placeholder="Nhập mật khẩu ban đầu (tối thiểu 8 ký tự)"
              maxLength={256}
              autoComplete="new-password"
            />
          </Form.Item>
        ) : null}
      </Form>
    </Modal>
  );
}
