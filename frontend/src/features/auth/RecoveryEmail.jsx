import { useState } from 'react'
import { Alert, Badge, Button, Input } from '../../components/ui/index.js'
import { useAuth } from './useAuth.js'
import OtpVerification from './OtpVerification.jsx'

export default function RecoveryEmail() {
  const { user, request, updateAccount } = useAuth()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [passwordError, setPasswordError] = useState('')
  const [challenge, setChallenge] = useState(null)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const local = user.signInMethods?.includes('PASSWORD')
  async function link(event) {
    event?.preventDefault()
    if (busy) return
    if (local && !password) { setPasswordError('Enter your current password.'); return }
    if (email.trim().length > 254 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) { setError('Enter a valid email address.'); return }
    setBusy(true); setMessage(''); setNotice(''); setError('')
    try {
      setChallenge(await request(challenge ? '/auth/me/email/resend' : '/auth/me/email/challenges', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ email: email.trim(), currentPassword: password || null }) }))
    } catch (failure) { setMessage(failure.message || 'A verification code could not be sent.') }
    finally { setBusy(false) }
  }
  async function verify(otp) {
    setBusy(true); setMessage(''); setNotice('')
    try {
      await updateAccount('/auth/me/email/verify', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ challengeId: challenge.challengeId, otp }) })
      setChallenge(null); setEmail(''); setPassword(''); setNotice('Your recovery email has been verified.')
    } catch (failure) { setMessage(failure.message || 'The code could not be verified.') }
    finally { setBusy(false) }
  }
  async function remove() {
    if (busy) return
    if (local && !password) { setPasswordError('Enter your current password.'); return }
    setBusy(true); setMessage(''); setNotice('')
    try {
      await updateAccount('/auth/me/email', { method: 'DELETE', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ currentPassword: password || null }) })
      setChallenge(null); setEmail(''); setPassword(''); setNotice('Your recovery email has been removed. You can still use your existing sign-in method.')
    } catch (failure) { setMessage(failure.message || 'Your email could not be removed.') }
    finally { setBusy(false) }
  }
  return <section className="stack" aria-labelledby="recovery-email-heading"><h3 id="recovery-email-heading">Recovery Email</h3>
    <p>{user.email || 'No recovery email linked.'}</p>
    <div><Badge tone={user.emailVerifiedAt ? 'success' : 'warning'}>{user.emailVerifiedAt ? 'Verified' : user.email ? 'Not verified' : 'Not linked'}</Badge></div>
    {!user.emailVerifiedAt && <Alert tone="info">Linking and verifying an email is optional and enables password recovery for accounts with a password.</Alert>}
    {!local && <div className="stack"><p>Confirm your identity with Google before managing your email. Your Google sign-in will stay connected.</p><Button variant="secondary" disabled={busy} onClick={() => window.location.assign('/api/oauth2/authorization/google?reauth=true')}>Confirm identity with Google</Button></div>}
    {message && <Alert tone="error">{message}</Alert>}{notice && <Alert tone="success">{notice}</Alert>}
    <form className="module-form" onSubmit={link} noValidate aria-busy={busy}>
      {local && <><Input label="Password to manage recovery email" type={showPassword ? 'text' : 'password'} autoComplete="current-password" required value={password} onChange={event => { setPassword(event.target.value); setPasswordError('') }} error={passwordError} disabled={busy} /><Button variant="ghost" aria-pressed={showPassword} disabled={busy} onClick={() => setShowPassword(current => !current)}>{showPassword ? 'Hide recovery email password' : 'Show recovery email password'}</Button></>}
      <Input label={user.email ? 'Verify or change email' : 'Email to link'} type="email" autoComplete="email" maxLength={254} required value={email} onChange={event => { setEmail(event.target.value); setError(''); setChallenge(null) }} error={error} disabled={busy} hint="Your existing email remains unchanged until the new address is verified." />
      <div className="row"><Button type="submit" loading={busy} disabled={Boolean(challenge)}>{user.email ? 'Send verification code' : 'Link Email'}</Button>{user.email && <Button variant="danger" disabled={busy} onClick={remove}>Remove Linked Email</Button>}</div>
    </form>
    {challenge && <OtpVerification challenge={challenge} onVerify={verify} onResend={link} busy={busy} />}
  </section>
}
