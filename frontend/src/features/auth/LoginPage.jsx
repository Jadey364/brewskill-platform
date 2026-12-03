import { useEffect, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { Alert, Button, Card, Input, PageHeader } from '../../components/ui/index.js'
import PublicLayout from '../../app/layouts/PublicLayout.jsx'
import { loginFeature } from './feature.js'
import { useAuth } from './useAuth.js'
import { authService } from './service.js'
import { trainingReturnPath } from '../training/trainingNavigation.js'
import { authenticationPath } from './authNavigation.js'

export default function LoginPage() {
  const { user, onboarding, signIn, authNotice } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [identifier, setIdentifier] = useState('')
  const [password, setPassword] = useState('')
  const [errors, setErrors] = useState({})
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const [googleEnabled, setGoogleEnabled] = useState(false)
  useEffect(() => { let active = true; authService.googleConfig?.().then(config => { if (active) setGoogleEnabled(config.enabled) }).catch(() => {}); return () => { active = false } }, [])
  if (onboarding) return <Navigate to="/onboarding" replace />
  if (user) return <Navigate to={trainingReturnPath(location.state?.trainingReturnTo, user.activeRoles[0]) ?? authenticationPath(user)} replace />

  async function submit(event) {
    event.preventDefault()
    if (busy) return
    const validation = {}
    if (!identifier.trim()) validation.identifier = 'Username or email is required.'
    else if (identifier.trim().length > 254) validation.identifier = 'Username or email must be at most 254 characters.'
    if (!password.trim()) validation.password = 'Password is required.'
    else if (new TextEncoder().encode(password).length > 72) validation.password = 'Password must be at most 72 UTF-8 bytes.'
    setErrors(validation)
    setMessage('')
    if (Object.keys(validation).length) return
    setBusy(true)
    try {
      const identity = await signIn(identifier.trim(), password)
      setPassword('')
      navigate(trainingReturnPath(location.state?.trainingReturnTo, identity.activeRoles?.[0]) ?? authenticationPath(identity), { replace: true })
    } catch (error) {
      setMessage(error.message || 'Sign-in failed. Please try again.')
      setPassword('')
    } finally { setBusy(false) }
  }
  return <PublicLayout>
    <PageHeader title={loginFeature.title} description={loginFeature.description} />
    {(location.state?.passwordChanged || authNotice === 'PASSWORD_CHANGED') && <Alert tone="success">Password changed. Please sign in with your new password.</Alert>}
    {location.state?.registered && <Alert tone="success">Account created. Sign in to choose your role.</Alert>}
    {new URLSearchParams(location.search).has('oauth_error') && <Alert tone="error">{new URLSearchParams(location.search).get('oauth_error') === 'email_conflict' ? 'An account already uses this email. Sign in with its existing method. Automatic Google linking is unavailable.' : 'Google sign-in could not be completed. Please try again.'}</Alert>}
    {message && <Alert tone="error">{message}</Alert>}
    <Card headingLevel={2} title="Account credentials" description="Sign-in lasts for this tab until the access token expires. Reloading requires signing in again.">
      <form className="module-form" onSubmit={submit} noValidate aria-busy={busy}>
        <Input label="Username or email" name="identifier" autoComplete="username" required value={identifier} onChange={event => setIdentifier(event.target.value)} error={errors.identifier} disabled={busy} />
        <Input label="Password" name="password" type="password" autoComplete="current-password" required value={password} onChange={event => setPassword(event.target.value)} error={errors.password} disabled={busy} />
        <Button type="submit" loading={busy}>{busy ? 'Signing in…' : 'Sign in'}</Button>
        <p>Don't have an account? <Link to="/register">Sign up</Link></p>
        <Button disabled={!googleEnabled || busy} onClick={googleEnabled ? () => { window.location.assign('/api/oauth2/authorization/google') } : undefined} variant="secondary">Continue with Google</Button>
        {!googleEnabled && <p>Google sign-in is not configured in this environment.</p>}
      </form>
    </Card>
  </PublicLayout>
}
