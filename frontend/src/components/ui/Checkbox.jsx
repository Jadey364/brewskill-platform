import { useId } from 'react'
import { cn } from '../../shared/utils/cn.js'

export default function Checkbox({ label, hint, error, id: suppliedId, className, ...props }) {
  const generatedId = useId()
  const id = suppliedId ?? generatedId
  const describedBy = [props['aria-describedby'], hint && `${id}-hint`, error && `${id}-error`].filter(Boolean).join(' ') || undefined
  return <div className={cn('field', className)}>
    <label className="checkbox-label" htmlFor={id}><input {...props} id={id} type="checkbox" aria-invalid={error ? true : props['aria-invalid']} aria-describedby={describedBy} /><span>{label}</span></label>
    {hint && <p className="field-hint" id={`${id}-hint`}>{hint}</p>}
    {error && <p className="field-error" id={`${id}-error`}>{error}</p>}
  </div>
}
