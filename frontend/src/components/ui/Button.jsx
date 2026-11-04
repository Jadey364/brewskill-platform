import { Link } from 'react-router-dom'
import { cn } from '../../shared/utils/cn.js'
import LoadingSpinner from './LoadingSpinner.jsx'

export default function Button({ variant = 'primary', loading = false, disabled = false, to, type = 'button', icon, children, className, onClick, ...props }) {
  const unavailable = disabled || loading
  const classes = cn('button', `button--${variant}`, className)
  const content = <>{loading ? <LoadingSpinner label={null} /> : icon}{children}</>
  if (to) return <Link {...props} to={to} className={classes} aria-disabled={unavailable || undefined} aria-busy={loading || undefined} tabIndex={unavailable ? -1 : undefined} onClick={event => { if (unavailable) event.preventDefault(); else onClick?.(event) }}>{content}</Link>
  return <button {...props} type={type} className={classes} disabled={unavailable} aria-busy={loading || undefined} onClick={onClick}>{content}</button>
}
