import { useEffect, useRef, useState } from 'react';
import { Alert, Button, Form, Input, Modal, Select } from 'antd';

import {
  UNIT_MODE_OPTIONS,
  UNIT_TYPE_OPTIONS,
  createAdminUnit,
  updateAdminUnit,
  type AdminUnitManagementItem,
  type UnitMode,
  type UnitType,
} from '../api/adminUnits';
import { ApiNetworkError, ApiRequestError } from '../api/errors';

interface AdminUnitModalProps {
  open: boolean;
  mode: 'create' | 'edit';
  unit: AdminUnitManagementItem | null;
  onCancel: () => void;
  onSuccess: (unitName: string, mode: 'create' | 'edit') => void | Promise<void>;
}

interface AdminUnitFormValues {
  code: string;
  name: string;
  unitType: UnitType;
  mode: UnitMode;
}

type AdminUnitFormField = keyof AdminUnitFormValues;

function resolveGeneralSubmitError(error: unknown): string {
  if (error instanceof ApiRequestError) {
    const apiMessage = error.apiError?.message?.trim();
    return apiMessage || error.message.trim() || 'Không thể lưu đơn vị xử lý. Vui lòng thử lại.';
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return 'Không thể lưu đơn vị xử lý. Vui lòng thử lại.';
}

export function AdminUnitModal({
  open,
  mode,
  unit,
  onCancel,
  onSuccess,
}: AdminUnitModalProps) {
  const [form] = Form.useForm<AdminUnitFormValues>();
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const submittingRef = useRef(false);

  const isEdit = mode === 'edit';

  useEffect(() => {
    if (!open) {
      submittingRef.current = false;
      setSubmitError(null);
      setSubmitting(false);
      return;
    }
    submittingRef.current = false;
    setSubmitError(null);
    if (isEdit && unit) {
      form.setFieldsValue({
        code: unit.code,
        name: unit.name,
        unitType: unit.unitType,
        mode: unit.mode,
      });
    } else {
      form.resetFields();
    }
  }, [open, isEdit, unit, form]);

  async function handleFinish(values: AdminUnitFormValues) {
    if (submittingRef.current) {
      return;
    }
    submittingRef.current = true;
    setSubmitting(true);
    setSubmitError(null);

    const trimmedName = values.name.trim();

    try {
      if (isEdit && unit) {
        await updateAdminUnit(unit.id, {
          name: trimmedName,
          unitType: values.unitType,
          mode: values.mode,
        });
      } else {
        await createAdminUnit({
          code: values.code.trim(),
          name: trimmedName,
          unitType: values.unitType,
          mode: values.mode,
        });
      }
      await onSuccess(trimmedName, mode);
    } catch (error: unknown) {
      if (error instanceof ApiRequestError && error.apiError?.fields?.length) {
        const visibleFields = new Set<AdminUnitFormField>(
          isEdit
            ? ['name', 'unitType', 'mode']
            : ['code', 'name', 'unitType', 'mode'],
        );

        const mappedErrors: Array<{ name: AdminUnitFormField; errors: string[] }> = [];
        const unmountedMessages: string[] = [];

        for (const item of error.apiError.fields) {
          if (visibleFields.has(item.field as AdminUnitFormField)) {
            mappedErrors.push({
              name: item.field as AdminUnitFormField,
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
      title={isEdit ? 'Sửa đơn vị xử lý' : 'Thêm đơn vị xử lý'}
      onCancel={submitting ? undefined : onCancel}
      destroyOnHidden
      maskClosable={false}
      closable={!submitting}
      footer={
        <div className="admin-unit-modal-footer">
          <Button onClick={onCancel} disabled={submitting}>
            Hủy
          </Button>
          <Button
            type="primary"
            htmlType="submit"
            form="admin-unit-form"
            loading={submitting}
          >
            {isEdit ? 'Lưu' : 'Thêm đơn vị'}
          </Button>
        </div>
      }
    >
      {!isEdit ? (
        <Alert
          type="info"
          showIcon
          title="Lưu ý: Chỉ thêm đơn vị đặt tại phường, không thêm cơ quan cấp thành phố."
          className="admin-unit-modal-alert"
        />
      ) : null}

      {submitError ? (
        <Alert
          type="error"
          showIcon
          title={submitError}
          className="admin-unit-modal-alert"
        />
      ) : null}

      <Form
        id="admin-unit-form"
        form={form}
        layout="vertical"
        onFinish={(values) => {
          void handleFinish(values);
        }}
      >
        <Form.Item
          name="code"
          label="Mã đơn vị"
          required={!isEdit}
          extra={isEdit ? 'Mã đơn vị không đổi được sau khi tạo.' : undefined}
          rules={
            isEdit
              ? undefined
              : [
                  {
                    validator: (_, value: string | undefined) => {
                      if (!(value ?? '').trim()) {
                        return Promise.reject(new Error('Vui lòng nhập mã đơn vị.'));
                      }
                      return Promise.resolve();
                    },
                  },
                ]
          }
        >
          <Input
            placeholder="Ví dụ: KTHTDT"
            readOnly={isEdit}
            aria-readonly={isEdit || undefined}
            autoComplete="off"
          />
        </Form.Item>

        <Form.Item
          name="name"
          label="Tên đơn vị"
          required
          rules={[
            {
              validator: (_, value: string | undefined) => {
                if (!(value ?? '').trim()) {
                  return Promise.reject(new Error('Vui lòng nhập tên đơn vị.'));
                }
                return Promise.resolve();
              },
            },
          ]}
        >
          <Input placeholder="Nhập tên đơn vị xử lý" autoComplete="off" />
        </Form.Item>

        <Form.Item
          name="unitType"
          label="Loại đơn vị"
          required
          rules={[{ required: true, message: 'Vui lòng chọn loại đơn vị.' }]}
        >
          <Select
            placeholder="Chọn loại đơn vị"
            options={UNIT_TYPE_OPTIONS.map((option) => ({
              value: option.value,
              label: option.label,
            }))}
          />
        </Form.Item>

        <Form.Item
          name="mode"
          label="Chế độ"
          required
          rules={[{ required: true, message: 'Vui lòng chọn chế độ đơn vị.' }]}
        >
          <Select
            placeholder="Chọn chế độ"
            options={UNIT_MODE_OPTIONS.map((option) => ({
              value: option.value,
              label: option.label,
            }))}
          />
        </Form.Item>
      </Form>
    </Modal>
  );
}
