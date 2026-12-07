import UserIdentity from '../../components/UserIdentity.jsx'
import { userIdentityLabel } from '../../components/userIdentityLabel.js'
import { useRef, useState } from 'react'
import { Alert, Button, Dialog, Select, Textarea } from '../../components/ui/index.js'

const labels = { lock: 'Lock Account', unlock: 'Unlock Account', deactivate: 'Deactivate Account', reactivate: 'Reactivate Account', role: 'Change Role' }
export default function AccountStatusDialog({ account, action: selected, onClose, onConfirm, onReload }) {
  const action = selected || (account.status === 'ACTIVE' ? 'lock' : 'unlock')
  const label = labels[action]
  const [reason, setReason] = useState('')
  const [role, setRole] = useState(account.role === 'TRAINER' ? 'BARISTA' : 'TRAINER')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const pending = useRef(false); const cancel = useRef(null)
  async function confirm(event) {
    event.preventDefault()
    if (pending.current || error?.status === 409 || !reason.trim()) return
    pending.current = true; setBusy(true); setError(null)
    try { await onConfirm(action, reason.trim(), role) }
    catch (failure) { setError(failure) }
    finally { pending.current = false; setBusy(false) }
  }
  return <Dialog open title={`${label}?`} initialFocusRef={cancel} onClose={() => { if (!pending.current) onClose() }}>
    <form className="stack" onSubmit={confirm}>
      <UserIdentity user={account} />
      <p>{action === 'lock' ? `Lock ${userIdentityLabel(account)}'s account? They will lose access, and existing sign-in tokens will be invalidated.` : action === 'unlock' || action === 'reactivate' ? `Restore ${userIdentityLabel(account)}'s sign-in eligibility? They must sign in again. Existing onboarding and Manager approval requirements still apply.` : action === 'deactivate' ? `Deactivate ${userIdentityLabel(account)}'s account? Access will be revoked. Historical business records will be preserved.` : `Change ${userIdentityLabel(account)}'s role? Business references may prevent this change. The user must sign in again. Manager access requires the existing approval workflow.`}</p>
      {action === 'role' && <Select label="New role" value={role} onChange={event => setRole(event.target.value)} disabled={busy}>{['BARISTA', 'TRAINER'].filter(value => value !== account.role).map(value => <option key={value}>{value}</option>)}</Select>}
      <Textarea label="Administrative reason" value={reason} onChange={event => setReason(event.target.value)} required maxLength={500} disabled={busy} />
      {error && <Alert tone="error"><p>{error.message || 'The account could not be updated.'}</p>{error.status === 409 && <Button variant="secondary" onClick={onReload}>Reload account</Button>}</Alert>}
      <div className="row"><Button ref={cancel} variant="secondary" disabled={busy} onClick={onClose}>Cancel</Button><Button type="submit" variant={['lock', 'deactivate'].includes(action) ? 'danger' : 'primary'} loading={busy} disabled={!reason.trim() || error?.status === 409}>{label}</Button></div>
    </form>
  </Dialog>
}
