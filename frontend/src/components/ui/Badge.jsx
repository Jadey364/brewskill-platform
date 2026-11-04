import { cn } from '../../shared/utils/cn.js'

export default function Badge({ tone = 'neutral', children, className, ...props }) {
  return <span {...props} data-tone={tone} className={cn('badge', className)}><span className="badge-dot" aria-hidden="true" />{children}</span>
}
