import { useId } from 'react'
import { cn } from '../../shared/utils/cn.js'

export default function FormControl({ as: Control = 'input', label, hint, error, id: suppliedId, className, children, ...props }) {
  const generatedId = useId()
  const id = suppliedId ?? generatedId
  const describedBy = [props['aria-describedby'], hint && `${id}-hint`, error && `${id}-error`].filter(Boolean).join(' ') || undefined
  return <div className={cn('field', className)}>
    {label && <label className="field-label" htmlFor={id}>{label}{props.required && <span aria-hidden="true"> *</span>}</label>}
    <Control {...props} id={id} className={cn('control', error && 'control--error')} aria-invalid={error ? true : props['aria-invalid']} aria-describedby={describedBy}>{children}</Control>
    {hint && <p className="field-hint" id={`${id}-hint`}>{hint}</p>}
    {error && <p className="field-error" id={`${id}-error`}>{error}</p>}
  </div>
}
