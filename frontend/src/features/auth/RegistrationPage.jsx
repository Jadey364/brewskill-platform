import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Alert, Button, Card, Input, PageHeader } from '../../components/ui/index.js'
import PublicLayout from '../../app/layouts/PublicLayout.jsx'
import { authService } from './service.js'
import { validRegistrationPassword, passwordHint } from './passwordPolicy.js'
import PasswordStrength from './PasswordStrength.jsx'

export default function RegistrationPage() {
  const [values, setValues] = useState({ fullName: '', username: '', email: '', password: '', confirmPassword: '' })
  const [errors, setErrors] = useState({})
  const [showPasswords, setShowPasswords] = useState(false)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const navigate = useNavigate()

  function update(event) {
    setValues(current => ({ ...current, [event.target.name]: event.target.value }))
    setErrors(current => ({ ...current, [event.target.name]: undefined, ...(event.target.name === 'password' ? { confirmPassword: undefined } : {}) }))
  }

  async function submit(event) {
    event.preventDefault()
    if (busy) return
    const invalid = {}
    if (!values.fullName.trim() || values.fullName.trim().length > 200) invalid.fullName = 'Enter your full name (up to 200 characters).'
    if (!/^[a-z0-9._-]{3,100}$/i.test(values.username.trim())) invalid.username = 'Use 3–100 letters, numbers, dots, underscores or hyphens.'
    if (values.email.trim() && (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(values.email.trim()) || values.email.trim().length > 254)) invalid.email = 'Enter a valid email address.'
    if (!validRegistrationPassword(values.password)) invalid.password = passwordHint
    if (!values.confirmPassword || values.confirmPassword !== values.password) invalid.confirmPassword = 'Passwords must match.'
    setErrors(invalid)
    setMessage('')
    if (Object.keys(invalid).length) return
    setBusy(true)
    try {
      await authService.register({ fullName: values.fullName.trim(), username: values.username.trim(), email: values.email.trim() || null, password: values.password })
      setValues({ fullName: '', username: '', email: '', password: '', confirmPassword: '' })
      navigate('/login', { replace: true, state: { registered: true } })
    } catch (error) { setMessage(error.message || 'Account creation failed. Please try again.') }
    finally { setBusy(false) }
  }

  return <PublicLayout>
    <PageHeader title="Create your BrewSkill account" description="Create your account, then sign in to choose your role." />
    <>
      {message && <Alert tone="error">{message}</Alert>}
      <Card headingLevel={2} title="Your account details" description="Email is optional. Use your username to sign in and verify an email later in Account Security.">
        <form className="module-form" onSubmit={submit} noValidate aria-busy={busy}>
          <Input label="Full name" name="fullName" autoComplete="name" required value={values.fullName} onChange={update} error={errors.fullName} disabled={busy} />
          <Input label="Username" name="username" autoComplete="username" required value={values.username} onChange={update} error={errors.username} disabled={busy} />
          <Input label="Email (optional)" name="email" type="email" autoComplete="email" value={values.email} onChange={update} error={errors.email} disabled={busy} />
          <Input label="Password" name="password" type={showPasswords ? 'text' : 'password'} autoComplete="new-password" required value={values.password} onChange={update} error={errors.password} hint={passwordHint} disabled={busy} />
          <PasswordStrength password={values.password} />
          <Input label="Confirm password" name="confirmPassword" type={showPasswords ? 'text' : 'password'} autoComplete="new-password" required value={values.confirmPassword} onChange={update} error={errors.confirmPassword} disabled={busy} />
          <div><Button variant="ghost" aria-pressed={showPasswords} onClick={() => setShowPasswords(current => !current)} disabled={busy}>{showPasswords ? 'Hide passwords' : 'Show passwords'}</Button></div>
          <Button type="submit" loading={busy}>{busy ? 'Creating account…' : 'Create account'}</Button>
          <p>Already have an account? <Link to="/login">Sign in</Link></p>
        </form>
      </Card>
    </>
  </PublicLayout>
}
