import { Card, Typography } from 'antd';

export function LoginPage() {
  return (
    <main className="login-page">
      <Card className="login-card">
        <Typography.Title level={1}>WRMS · Phường Hòa Xuân</Typography.Title>
        <Typography.Title level={2}>Đăng nhập</Typography.Title>
        <Typography.Paragraph>
          Phiên làm việc không hợp lệ hoặc đã hết hạn. Màn hình đăng nhập thật
          sẽ được bổ sung trong Epic 1.
        </Typography.Paragraph>
      </Card>
    </main>
  );
}
