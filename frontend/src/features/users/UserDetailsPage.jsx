import { useEffect, useMemo, useRef, useState } from 'react'
import { useLocation, useParams } from 'react-router-dom'
import { Alert, Badge, Button, Card, LoadingSpinner, PageHeader } from '../../components/ui/index.js'
import BackButton from '../../app/components/BackButton.jsx'
import { useAuth } from '../auth/useAuth.js'
import UserAvatar from '../auth/UserAvatar.jsx'
import { createUserService } from './service.js'
import AccountStatusDialog from './AccountStatusDialog.jsx'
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
  async function changeStatus(action) {
    const updated = await service.changeStatus(dialog, action)
    if (!active.current.mounted || active.current.id !== recordId) return
    setDialog(null)
    setResult({ key, account: updated })
    setNotice(action === 'lock' ? 'Account locked successfully. Existing sign-in tokens are no longer valid.' : 'Account unlocked successfully. The user must sign in again.')
    // A committed write stays successful even if the subsequent read fails.
    setRevision(value => value + 1)
  }
  return <div className="stack stack-lg">
    <PageHeader title="User details" description="Review account information and access." actions={<BackButton fallbackTo={`/workspace/admin/users${location.search}`} />} />
    {notice && <Alert tone="success" onDismiss={() => setNotice('')}>{notice}</Alert>}
    {!current ? <LoadingSpinner label="Loading user details" /> : current.error ? <Alert tone="error"><div className="stack"><p>{current.error}</p><Button variant="secondary" onClick={() => setRevision(value => value + 1)}>Retry loading account</Button></div></Alert> : <>
      <Card><div className="users-identity"><UserAvatar user={{ fullName: account.fullName, username: account.username }} large /><div className="stack"><h2 className="text-section">{account.fullName}</h2><div className="row"><Badge>{account.role || 'Not assigned'}</Badge><Badge tone={account.status === 'ACTIVE' ? 'success' : account.status === 'LOCKED' ? 'error' : 'neutral'}>{account.status}</Badge></div></div></div></Card>
      <Card title="Account Information" headingLevel={2}><dl className="users-information">
        {[['Full name', account.fullName], ['Username', account.username || 'Not provided'], ['Email address', account.email || 'Not provided'], ['Role', account.role || 'Not assigned'], ['Account status', account.status], ['Onboarding status', account.onboardingStatus.replaceAll('_', ' ')], ['Account created', account.createdAt ? new Date(account.createdAt).toLocaleString() : 'Not recorded']].map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}
      </dl></Card>
      <Card title="Account Actions" headingLevel={2}>
        <div className="stack">
          <p>{ownAccount ? 'You cannot lock your own account.' : account.status === 'INACTIVE' ? 'Inactive accounts cannot be locked or unlocked here.' : account.status === 'LOCKED' ? 'Unlocking restores sign-in eligibility while preserving onboarding and approval requirements.' : 'Locking prevents account access and invalidates existing sign-in tokens.'}</p>
          <div className="row"><Button variant={account.status === 'LOCKED' ? 'primary' : 'danger'} disabled={ownAccount || account.status === 'INACTIVE'} onClick={() => setDialog(account)}>{account.status === 'LOCKED' ? 'Unlock Account' : 'Lock Account'}</Button><Button variant="secondary" onClick={reload}>Reload account</Button></div>
        </div>
      </Card>
    </>}
    {dialog?.id === account?.id && account && <AccountStatusDialog account={dialog} onClose={() => setDialog(null)} onConfirm={changeStatus} onReload={reload} />}
  </div>
}
