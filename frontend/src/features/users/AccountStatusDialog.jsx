import { useRef, useState } from 'react'
import { Alert, Button, Dialog } from '../../components/ui/index.js'

export default function AccountStatusDialog({ account, onClose, onConfirm, onReload }) {
  const locking = account.status === 'ACTIVE'
  const action = locking ? 'Lock Account' : 'Unlock Account'
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const pending = useRef(false)
  const cancel = useRef(null)
  async function confirm() {
    if (pending.current || error?.status === 409) return
    pending.current = true; setBusy(true); setError(null)
    try { await onConfirm(locking ? 'lock' : 'unlock') }
    catch (failure) { setError(failure) }
    finally { pending.current = false; setBusy(false) }
  }
  return <Dialog open title={`${action}?`} initialFocusRef={cancel} onClose={() => { if (!pending.current) onClose() }}>
    <div className="stack">
      <p>{locking ? `Lock ${account.fullName}'s account? They will lose access, and existing sign-in tokens will be invalidated.` : `Unlock ${account.fullName}'s account? They must sign in again. Existing onboarding and Manager approval requirements still apply.`}</p>
      {error && <Alert tone="error"><p>{error.message || 'The account could not be updated.'}</p>{error.status === 409 && <Button variant="secondary" onClick={onReload}>Reload account</Button>}</Alert>}
      <div className="row"><Button ref={cancel} variant="secondary" disabled={busy} onClick={onClose}>Cancel</Button><Button variant={locking ? 'danger' : 'primary'} loading={busy} disabled={error?.status === 409} onClick={confirm}>{action}</Button></div>
    </div>
  </Dialog>
}
