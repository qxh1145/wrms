import { Alert, Card, Typography } from 'antd';
import type { ConfigProjectionResponse } from '@cfrms/api-client';

type DeploymentMetadata = Pick<ConfigProjectionResponse, 'sourceUrl' | 'commit'>;

interface AboutPageProps {
  config: DeploymentMetadata;
}

function safeSourceUrl(sourceUrl: string): string | undefined {
  try {
    const url = new URL(sourceUrl);
    return url.protocol === 'http:' || url.protocol === 'https:'
      ? url.toString()
      : undefined;
  } catch {
    return undefined;
  }
}

export function AboutPage({ config }: AboutPageProps) {
  const sourceUrl = safeSourceUrl(config.sourceUrl);

  return (
    <Card>
      <Typography.Title level={2}>Giới thiệu</Typography.Title>
      {sourceUrl ? (
        <Typography.Link
          href={sourceUrl}
          target="_blank"
          rel="noopener noreferrer"
        >
          Mã nguồn (AGPL-3.0)
        </Typography.Link>
      ) : (
        <Alert
          type="error"
          showIcon
          title="Địa chỉ mã nguồn trong cấu hình không hợp lệ."
        />
      )}
      <p className="commit-reference">
        Mã commit đang chạy: <code>{config.commit}</code>
      </p>
    </Card>
  );
}
