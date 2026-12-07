import { useId } from 'react'
import { validRegistrationPassword } from './passwordPolicy.js'

export default function PasswordStrength({ password }) {
  const id = useId()
  if (!password) return null
  const length = Array.from(password).length
  const repetitive = new Set(Array.from(password.toLocaleLowerCase())).size < 4
    || /password|qwerty|123456|abcdef/i.test(password)
  const value = !validRegistrationPassword(password) ? 0 : repetitive || length < 12 ? 1 : length < 16 ? 2 : 3
  const label = ['Does not meet requirements', 'Weak', 'Fair', 'Strong'][value]
  return <div className="stack"><p>Password strength: {label}</p>
    <meter id={id} aria-label="Strength of new password" min="0" max="3" value={value} aria-describedby={`${id}-hint`}>{value} of 3</meter>
    <p className="field-hint" id={`${id}-hint`}>Guidance only. Choose a long, unique password you do not use elsewhere.</p>
  </div>
}
