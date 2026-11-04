import { cn } from '../../shared/utils/cn.js'
import Button from './Button.jsx'
import Icon from './Icon.jsx'

export default function Alert({ tone = 'info', title, children, onDismiss, className, ...props }) {
  return <div role={tone === 'error' || tone === 'warning' ? 'alert' : 'status'} {...props} data-tone={tone} className={cn('alert', className)}>
    <Icon name={tone === 'success' ? 'check' : 'info'} /><div className="alert-content">{title && <p className="alert-title">{title}</p>}{children && <div>{children}</div>}</div>
    {onDismiss && <Button variant="ghost" className="icon-button" aria-label="Dismiss message" onClick={onDismiss} icon={<Icon name="close" />} />}
  </div>
}
