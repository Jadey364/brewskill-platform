import { useEffect, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { Alert, Button, Card, Checkbox, Input, LoadingSpinner, PageHeader } from '../../components/ui/index.js'
import PublicLayout from '../../app/layouts/PublicLayout.jsx'
import { loginFeature } from './feature.js'
import { useAuth } from './useAuth.js'
import { authService } from './service.js'
import { trainingReturnPath } from '../training/trainingNavigation.js'
import { authenticationPath } from './authNavigation.js'
import { clearRememberedLogin, readRememberedLogin, saveRememberedLogin } from './rememberedLogin.js'
import GoogleMark from '../../components/GoogleMark.jsx'

export default function LoginPage() {
  const { user, onboarding, signIn, authNotice, restoring } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [rememberedLogin] = useState(readRememberedLogin)
  const [identifier, setIdentifier] = useState(rememberedLogin.identifier)
  const [password, setPassword] = useState('')
  const [showPassword,setShowPassword]=useState(false)
  const [rememberMe,setRememberMe]=useState(rememberedLogin.rememberMe)
  const [errors, setErrors] = useState({})
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const [googleEnabled, setGoogleEnabled] = useState(false)
  useEffect(() => { let active = true; authService.googleConfig?.().then(config => { if (active) setGoogleEnabled(config.enabled) }).catch(() => {}); return () => { active = false } }, [])
  if (restoring) return <PublicLayout><LoadingSpinner label="Restoring your session" /></PublicLayout>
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
      const identity = await signIn(identifier.trim(), password, ...(rememberMe ? [true] : []))
      if (rememberMe) saveRememberedLogin(identifier.trim())
      else clearRememberedLogin()
      setPassword('')
      navigate(trainingReturnPath(location.state?.trainingReturnTo, identity.activeRoles?.[0]) ?? authenticationPath(identity), { replace: true })
    } catch (error) {
      setMessage(error.message || 'Sign-in failed. Please try again.')
      setPassword('')
    } finally { setBusy(false) }
  }
  return <PublicLayout>
    <PageHeader title={loginFeature.title} eyebrow="Your workspace" description={loginFeature.description} />
    {(location.state?.passwordChanged || authNotice === 'PASSWORD_CHANGED') && <Alert tone="success">Password changed. Please sign in with your new password.</Alert>}
    {location.state?.passwordReset && <Alert tone="success">Password reset. Sign in with your new password.</Alert>}
    {authNotice === 'SESSION_EXPIRED' && <Alert tone="info">Your session has expired. Please sign in again.</Alert>}
    {authNotice === 'RESTORE_FAILED' && <Alert tone="warning">Your session could not be restored. Please try signing in again.</Alert>}
    {location.state?.registered && <Alert tone="success">Account created. Sign in to choose your role.</Alert>}
    {new URLSearchParams(location.search).has('oauth_error') && <Alert tone="error">{new URLSearchParams(location.search).get('oauth_error') === 'email_conflict' ? 'An account already uses this email. Sign in with its existing method. Automatic Google linking is unavailable.' : 'Google sign-in could not be completed. Please try again.'}</Alert>}
    {message && <Alert tone="error">{message}</Alert>}
    <Card headingLevel={2} title="Account credentials" description="Sign in to continue to your workspace.">
      <form className="module-form" onSubmit={submit} noValidate aria-busy={busy}>
        <Input label="Username or email" name="identifier" autoComplete="username" required value={identifier} onChange={event => { setIdentifier(event.target.value);setErrors(current=>({...current,identifier:undefined})) }} error={errors.identifier} disabled={busy} />
        <Input label="Password" name="password" type={showPassword ? 'text' : 'password'} autoComplete="current-password" required value={password} onChange={event => { setPassword(event.target.value);setErrors(current=>({...current,password:undefined})) }} error={errors.password} disabled={busy} />
        <div className="row"><Button variant="ghost" aria-pressed={showPassword} onClick={()=>setShowPassword(current=>!current)} disabled={busy}>{showPassword ? 'Hide password' : 'Show password'}</Button><Link to="/forgot-password">Forgot password?</Link></div>
        <Checkbox label="Remember me" hint="Remember your username or email and stay signed in on this browser for up to 30 days. Use only on a trusted device." checked={rememberMe} onChange={event=>{ setRememberMe(event.target.checked);if (!event.target.checked) clearRememberedLogin() }} disabled={busy} />
        <Button type="submit" loading={busy}>{busy ? 'Signing in…' : 'Sign in'}</Button>
        <p>Don't have an account? <Link to="/register">Sign up</Link></p>
        <div className="auth-divider"><span>or</span></div>
        <Button className="google-button" disabled={!googleEnabled || busy} onClick={googleEnabled ? () => { window.location.assign(`/api/oauth2/authorization/google${rememberMe ? '?remember=true' : ''}`) } : undefined} variant="secondary"><GoogleMark />Continue with Google</Button>
        {!googleEnabled && <p>Google sign-in is not configured in this environment.</p>}
      </form>
    </Card>
  </PublicLayout>
}
