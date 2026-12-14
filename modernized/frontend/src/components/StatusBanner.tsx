import React from 'react';

interface StatusBannerProps {
  returnCode: string | null;
  message: string | null;
}

const RC_LABELS: Record<string, string> = {
  '00': 'SUCCESS',
  '01': 'NOT FOUND',
  '02': 'CONCURRENCY CONFLICT',
  '70': 'FK / CUSTOMER MISSING',
  '90': 'DB / INTERNAL ERROR',
  '98': 'VALIDATION ERROR',
  '99': 'UNSUPPORTED',
};

export const StatusBanner: React.FC<StatusBannerProps> = ({ returnCode, message }) => {
  if (!returnCode && !message) return null;
  const rc = returnCode || '90';
  const cls =
    rc === '00' ? 'rc-00' : rc === '01' ? 'rc-01' : rc === '02' ? 'rc-02' : 'rc-err';

  return (
    <div className={`status-banner ${cls}`} role="status" data-testid="status-banner">
      <span>{message}</span>
      <span className="rc-badge" data-testid="return-code-badge">
        RC {rc} · {RC_LABELS[rc] || 'ERROR'}
      </span>
    </div>
  );
};
