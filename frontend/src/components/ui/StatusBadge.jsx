import Badge from './Badge.jsx'

const tones = {
  ACTIVE: 'success', COMPLETED: 'success', ASSESSED: 'success', ISSUED: 'success', APPROVED: 'success',
  PENDING: 'warning', PENDING_APPROVAL: 'warning', DUE_SOON: 'warning',
  IN_PROGRESS: 'info', LOCKED: 'error', REJECTED: 'error', CANCELLED: 'error', OVERDUE: 'error',
}

export default function StatusBadge({ value, children, ...props }) {
  return <Badge tone={tones[value] ?? 'neutral'} {...props}>{children ?? value}</Badge>
}
