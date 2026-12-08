import { Card, Typography } from 'antd';

import type { WebRole } from '../app/roles';

interface WorkspacePageProps {
  role: WebRole;
}

const roleTitles: Record<WebRole, string> = {
  ADMIN: 'Admin',
  WARD_OFFICER: 'Cán bộ phường',
  WARD_LEADER: 'Lãnh đạo',
};

export function WorkspacePage({ role }: WorkspacePageProps) {
  return (
    <Card>
      <Typography.Title level={2}>Trang chủ</Typography.Title>
      <Typography.Paragraph>
        Vỏ web đã sẵn sàng cho {roleTitles[role]}. Màn hình nghiệp vụ sẽ được
        thêm theo từng Epic.
      </Typography.Paragraph>
    </Card>
  );
}
