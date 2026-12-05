import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import PublicLayout from '../../app/layouts/PublicLayout.jsx'
import { Alert, Button, Card, Input, PageHeader } from '../../components/ui/index.js'
import { authService } from './service.js'
import { passwordHint, validRegistrationPassword } from './passwordPolicy.js'
import OtpVerification from './OtpVerification.jsx'
import PasswordStrength from './PasswordStrength.jsx'
import { useAuth } from './useAuth.js'

export default function ForgotPasswordPage() {
  const { clearSignIn } = useAuth()
  const [email, setEmail] = useState('')
  const [challenge, setChallenge] = useState(null)
  const [authorization, setAuthorization] = useState(null)
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [show, setShow] = useState(false)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [errors, setErrors] = useState({})
  const navigate = useNavigate()

  async function request(event) {
    event?.preventDefault()
    if (busy) return
    if (email.trim().length > 254 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) { setErrors({ email: 'Enter a valid recovery email.' }); return }
    setBusy(true); setMessage(''); setErrors({})
    try { setChallenge(await authService.recoveryRequest(email.trim())); setAuthorization(null) }
    catch (error) { setMessage(error.message || 'Recovery could not be started. Please try again.') }
    finally { setBusy(false) }
  }
  async function verify(otp) {
    setBusy(true); setMessage('')
    try { setAuthorization((await authService.recoveryVerify(challenge.challengeId, otp)).authorization) }
    catch (error) { setMessage(error.message || 'The code could not be verified. Please try again.') }
    finally { setBusy(false) }
  }
  async function reset(event) {
    event.preventDefault()
    if (busy) return
    const invalid = {}
    if (!validRegistrationPassword(password)) invalid.password = passwordHint
    if (!confirm || confirm !== password) invalid.confirm = 'Passwords must match.'
    setErrors(invalid); setMessage('')
    if (Object.keys(invalid).length) return
    setBusy(true)
    try {
      await authService.recoveryReset(authorization, password, confirm)
      clearSignIn()
      setAuthorization(null); setPassword(''); setConfirm('')
      navigate('/login', { replace: true, state: { passwordReset: true } })
    } catch (error) {
      setMessage(error.message || 'Password reset failed. Please try again.')
      if (error.code === 'RESET_AUTHORIZATION_INVALID') { setAuthorization(null); setChallenge(null); setPassword(''); setConfirm('') }
    } finally { setBusy(false) }
  }
  return <PublicLayout><PageHeader title="Recover your account" description="Use your verified recovery email to reset your password." />
    {message && <Alert tone="error">{message}</Alert>}
    <Card title={authorization ? 'Choose a new password' : challenge ? 'Check your email' : 'Forgot password'}>
      {authorization ? <form className="module-form" onSubmit={reset} noValidate aria-busy={busy}>
        <Input label="New password" type={show ? 'text' : 'password'} autoComplete="new-password" required value={password} onChange={event => { setPassword(event.target.value); setErrors({}) }} error={errors.password} hint={passwordHint} disabled={busy} />
        <PasswordStrength password={password} />
        <Input label="Confirm new password" type={show ? 'text' : 'password'} autoComplete="new-password" required value={confirm} onChange={event => { setConfirm(event.target.value); setErrors(current => ({ ...current, confirm: undefined })) }} error={errors.confirm} disabled={busy} />
        <Button variant="ghost" aria-pressed={show} disabled={busy} onClick={() => setShow(current => !current)}>{show ? 'Hide passwords' : 'Show passwords'}</Button>
        <Button type="submit" loading={busy}>Reset password</Button>
      </form> : challenge ? <div className="stack"><OtpVerification challenge={challenge} onVerify={verify} onResend={request} busy={busy} /><Button variant="ghost" disabled={busy} onClick={() => { setChallenge(null); setMessage('') }}>Use another email</Button></div> : <form className="module-form" onSubmit={request} noValidate aria-busy={busy}>
        <Input label="Recovery email" type="email" autoComplete="email" required maxLength={254} value={email} onChange={event => { setEmail(event.target.value); setErrors({}) }} error={errors.email} disabled={busy} />
        <Button type="submit" loading={busy}>Send recovery code</Button>
      </form>}
      <p className="field-hint">Email linking is optional. If you have no verified recovery email, contact an administrator. For Google sign-in, continue with Google.</p>
      <Link to="/login">Return to Sign In</Link>
    </Card>
  </PublicLayout>
}
