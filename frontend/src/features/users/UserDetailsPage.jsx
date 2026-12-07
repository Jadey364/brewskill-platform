import { useEffect, useMemo, useRef, useState } from 'react'
import { useLocation, useParams } from 'react-router-dom'
import { Alert, Badge, Button, Card, LoadingSpinner, PageHeader } from '../../components/ui/index.js'
import BackButton from '../../app/components/BackButton.jsx'
import { useAuth } from '../auth/useAuth.js'
import UserAvatar from '../auth/UserAvatar.jsx'
import { createUserService } from './service.js'
import AccountStatusDialog from './AccountStatusDialog.jsx'
import AuditLogsPage from './AuditLogsPage.jsx'
import './users.css'

export default function UserDetailsPage() {
  const { recordId } = useParams()
  const location = useLocation()
  const { request, user } = useAuth()
  const service = useMemo(() => createUserService(request), [request])
  const [revision, setRevision] = useState(0)
  const key = `${recordId}:${revision}`
  const [result, setResult] = useState(null)
  const [dialog, setDialog] = useState(null)
  const [notice, setNotice] = useState('')
  const active = useRef({ id: recordId, mounted: true })
  useEffect(() => {
    active.current = { id: recordId, mounted: true }
    return () => { active.current.mounted = false }
  }, [recordId])
  useEffect(() => {
    let active = true
    service.details(recordId).then(account => { if (active) setResult({ key, account }) })
      .catch(error => { if (active) setResult({ key, error: error.message }) })
    return () => { active = false }
  }, [service, recordId, key])
  const current = result?.key === key ? result : null
  const account = current?.account
  const ownAccount = account?.id === user.userId
  function reload() { setDialog(null); setRevision(value => value + 1) }
  async function changeStatus(action, reason, role) {
    const updated = await service.changeStatus(dialog.account, action, reason, role)
    if (!active.current.mounted || active.current.id !== recordId) return
    setDialog(null)
    setResult({ key, account: updated })
    setNotice(({ lock: 'Account locked successfully. Existing sign-in tokens are no longer valid.', unlock: 'Account unlocked successfully. The user must sign in again.', deactivate: 'Account deactivated successfully. Historical records are preserved.', reactivate: 'Account reactivated successfully. The user must sign in again.', role: 'Role changed successfully. The user must sign in again.' })[action])
    // A committed write stays successful even if the subsequent read fails.
    setRevision(value => value + 1)
  }
  return <div className="stack stack-lg">
    <PageHeader title="User details" description="Review account information and access." actions={<BackButton fallbackTo={`/workspace/admin/users${location.search}`} />} />
    {notice && <Alert tone="success" onDismiss={() => setNotice('')}>{notice}</Alert>}
    {!current ? <LoadingSpinner label="Loading user details" /> : current.error ? <Alert tone="error"><div className="stack"><p>{current.error}</p><Button variant="secondary" onClick={() => setRevision(value => value + 1)}>Retry loading account</Button></div></Alert> : <>
      <Card><div className="users-identity"><UserAvatar user={{ fullName: account.fullName, username: account.username }} large /><div className="stack"><h2 className="text-section">{account.fullName}</h2><div className="row"><Badge>{account.role || 'Not assigned'}</Badge><Badge tone={account.status === 'ACTIVE' ? 'success' : account.status === 'LOCKED' ? 'error' : 'neutral'}>{account.status}</Badge></div></div></div></Card>
      <Card title="Account Information" headingLevel={2}><dl className="users-information">
        {[['Full name', account.fullName], ['Username', account.username || 'Not provided'], ['Email address', account.email || 'Not provided'], ['Role', account.role || 'Not assigned'], ['Account status', account.status], ['Onboarding status', account.onboardingStatus.replaceAll('_', ' ')], ['Last login', account.lastLoginAt ? new Date(account.lastLoginAt).toLocaleString() : 'Not recorded'], ['Authentication methods', account.signInMethods?.join(', ') || 'Not recorded'], ['Account created', account.createdAt ? new Date(account.createdAt).toLocaleString() : 'Not recorded']].map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}
      </dl></Card>
      <Card title="Account Actions" headingLevel={2}>
        <div className="stack">
          <p>{ownAccount ? 'You cannot change your own account access.' : account.role === 'ADMIN' ? 'ADMIN accounts require controlled provisioning.' : 'Access changes require confirmation and a reason. Historical business records are preserved.'}</p>
          <div className="row">
            <Button variant={account.status === 'LOCKED' ? 'primary' : 'danger'} disabled={ownAccount || account.role === 'ADMIN' || account.status === 'INACTIVE'} onClick={() => setDialog({ account, action: account.status === 'LOCKED' ? 'unlock' : 'lock' })}>{account.status === 'LOCKED' ? 'Unlock Account' : 'Lock Account'}</Button>
            <Button variant={account.status === 'INACTIVE' ? 'primary' : 'danger'} disabled={ownAccount || account.role === 'ADMIN'} onClick={() => setDialog({ account, action: account.status === 'INACTIVE' ? 'reactivate' : 'deactivate' })}>{account.status === 'INACTIVE' ? 'Reactivate Account' : 'Deactivate Account'}</Button>
            <Button variant="secondary" disabled={ownAccount || account.role === 'ADMIN' || account.status !== 'ACTIVE' || account.onboardingStatus !== 'COMPLETED'} onClick={() => setDialog({ account, action: 'role' })}>Change Role</Button>
            <Button variant="secondary" onClick={reload}>Reload account</Button>
          </div>
        </div>
      </Card>
      <AuditLogsPage key={`${account.id}:${revision}`} targetId={account.id} />
    </>}
    {dialog?.account.id === account?.id && account && <AccountStatusDialog account={dialog.account} action={dialog.action} onClose={() => setDialog(null)} onConfirm={changeStatus} onReload={reload} />}
  </div>
}
