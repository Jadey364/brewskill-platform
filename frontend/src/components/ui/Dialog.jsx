import { useEffect, useId, useRef } from 'react'
import { cn } from '../../shared/utils/cn.js'
import { useBodyScrollLock } from '../../shared/hooks/useBodyScrollLock.js'
import Button from './Button.jsx'
import Icon from './Icon.jsx'

export default function Dialog({ open, onClose, title, description, children, footer, initialFocusRef, id, variant = 'modal', className }) {
  const root = useRef(null)
  const titleId = useId()
  const descriptionId = useId()
  useBodyScrollLock(open)
  useEffect(() => {
    if (!open) return
    const dialog = root.current
    const trigger = document.activeElement
    dialog.showModal()
    const focusTarget = initialFocusRef?.current ?? dialog.querySelector('button:not(:disabled), input:not(:disabled), [href], select:not(:disabled), textarea:not(:disabled)')
    focusTarget?.focus()
    return () => {
      if (dialog.open) dialog.close()
      if (trigger?.isConnected) trigger.focus()
    }
  }, [open, initialFocusRef])
  function trapTab(event) {
    if (event.key !== 'Tab') return
    const controls = [...root.current.querySelectorAll('a[href], button:not(:disabled), input:not(:disabled), select:not(:disabled), textarea:not(:disabled), [tabindex]')]
      .filter(node => node.tabIndex >= 0 && !node.closest('[hidden], [inert]') && node.getClientRects().length > 0)
    const first = controls[0]
    const last = controls.at(-1)
    if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus() }
    else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus() }
  }
  if (!open) return null
  return <dialog ref={root} id={id} className={cn('dialog', `dialog--${variant}`, className)} aria-labelledby={titleId} aria-describedby={description ? descriptionId : undefined} onKeyDown={trapTab} onCancel={event => { event.preventDefault(); onClose() }}>
    <div className="dialog-header"><div className="stack dialog-heading"><h2 id={titleId}>{title}</h2>{description && <p id={descriptionId} className="text-muted text-small">{description}</p>}</div><Button variant="ghost" className="icon-button" aria-label="Close dialog" onClick={onClose} icon={<Icon name="close" />} /></div>
    <div className="dialog-body">{children}</div>
    {footer && <div className="dialog-footer">{footer}</div>}
  </dialog>
}
