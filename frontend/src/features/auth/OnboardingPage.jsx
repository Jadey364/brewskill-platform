import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import PublicLayout from '../../app/layouts/PublicLayout.jsx'
import { Alert, Button, Card, PageHeader } from '../../components/ui/index.js'
import { useAuth } from './useAuth.js'
import { authenticationPath } from './authNavigation.js'
export default function OnboardingPage() {
  const { user, onboarding, selectRoles, refreshOnboarding, clearSignIn } = useAuth()
  const [selectedRole, setSelectedRole] = useState('')
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const navigate = useNavigate()
  if (user) return <Navigate to={authenticationPath(user)} replace />
  if (!onboarding) return <Navigate to="/login" replace />
  const pending = onboarding.onboardingStatus === 'PENDING_APPROVAL'
  async function submit(event) {
    event.preventDefault()
    if (busy) return
    if (!selectedRole) { setMessage('Choose exactly one role.'); return }
    setBusy(true); setMessage('')
    try { navigate(authenticationPath(await selectRoles([selectedRole])), { replace: true }) }
    catch (error) { setMessage(error.message || 'Role selection failed. Please sign in again.') }
    finally { setBusy(false) }
  }
  async function refresh() {
    setBusy(true); setMessage('')
    try { await refreshOnboarding() }
    catch (error) { setMessage(error.message || 'Status could not be refreshed. Please sign in again.') }
    finally { setBusy(false) }
  }
  return <PublicLayout><PageHeader title={pending ? 'Manager Approval Pending' : 'Choose Your Role'} description={pending ? 'An administrator must approve your Manager request before you can enter the workspace.' : 'Choose one role: Barista, Trainer, or Manager. Your approved role will be saved for future sign-ins.'} />
    {message && <Alert tone="error">{message}</Alert>}
    {onboarding.approval?.status === 'REJECTED' && <Alert tone="warning" title="Manager request rejected">{onboarding.approval.reason || 'Choose one role or submit a new Manager request.'}</Alert>}
    <Card title={pending ? 'Current request' : 'Workspace roles'}>
      {pending ? <div className="stack"><p>Status: {onboarding.approval?.status ?? 'PENDING'}. Sign in again after an administrator reviews your request.</p><Button loading={busy} onClick={refresh}>Refresh status</Button></div> : <form className="module-form" onSubmit={submit} aria-busy={busy}>
        <fieldset className="auth-role-options" disabled={busy}>
          <legend>Choose one role</legend>
          {[
            ['BARISTA', 'Barista', 'Practice and follow your learning progress.'],
            ['TRAINER', 'Trainer', 'Training access remains subject to assigned programs and learners.'],
            ['MANAGER', 'Manager', 'Requires administrator approval before workspace access.'],
          ].map(([value, label, hint]) => <div className="field" key={value}>
            <label className="checkbox-label"><input type="radio" name="onboarding-role" value={value} checked={selectedRole === value} onChange={() => setSelectedRole(value)} aria-describedby={`role-${value}-hint`} /><span>{label}</span></label>
            <p className="field-hint" id={`role-${value}-hint`}>{hint}</p>
          </div>)}
        </fieldset>
        <Button type="submit" loading={busy}>{selectedRole === 'MANAGER' ? 'Request Manager access' : 'Save role and continue'}</Button>
      </form>}
    </Card><Button variant="secondary" onClick={clearSignIn}>Return to Sign In</Button>
  </PublicLayout>
}
