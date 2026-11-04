import { cn } from '../../shared/utils/cn.js'

export default function LoadingSpinner({ label = 'Loading', className }) {
  return <span className={cn('loading-indicator', className)} role={label ? 'status' : undefined} aria-hidden={label ? undefined : true}>
    <span className="spinner" />{label && <span className="sr-only">{label}</span>}
  </span>
}
