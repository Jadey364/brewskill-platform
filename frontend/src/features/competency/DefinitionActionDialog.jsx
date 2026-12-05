import { useRef, useState } from 'react'
import { Alert, Button, Dialog, Input } from '../../components/ui/index.js'
import useUnsavedForm from './useUnsavedForm.js'
import DiscardChanges from './DiscardChanges.jsx'

export default function DefinitionActionDialog({ action, kind, record, blockers = [], onClose, onSubmit }) {
  const duplicate = action === 'Duplicate'
  const [name, setName] = useState(`${record.name} Copy`)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const pending = useRef(false)
  const cancel = useRef(null)
  const guard = useUnsavedForm(duplicate && name !== `${record.name} Copy`, busy, onClose)
  async function submit(event) {
    event.preventDefault()
    if (pending.current || blockers.length) return
    if (duplicate && !name.trim()) { setError(`${kind} Name is required.`); return }
    pending.current = true; setBusy(true); setError('')
    try { await onSubmit({ name: name.trim(), version: record.version }) }
    catch (failure) { setError(failure.message || 'The operation could not be completed.') }
    finally { pending.current = false; setBusy(false) }
  }
  return <><Dialog open title={`${action} ${kind}`} description={record.name} initialFocusRef={cancel} onClose={guard.requestClose}>
    <form className="stack" onSubmit={submit} noValidate aria-busy={busy}>
      {error && <Alert tone="error">{error}</Alert>}
      {blockers.length > 0 && <Alert tone="warning">{blockers.join(' ')}</Alert>}
      {duplicate ? <><Input label={`New ${kind} Name`} required maxLength={200} value={name} onChange={event => setName(event.target.value)} disabled={busy} />
        <p className="text-muted">Only competency definitions are copied. History and usage are excluded.{kind === 'Group' && ' Archived skills are excluded.'}</p></>
        : <p>{action === 'Delete' ? 'Permanently delete this group? This cannot be undone.' : action === 'Archive' ? 'Archived definitions are unavailable for new Training Program links. Existing history is preserved.' : 'Restore this definition for future use? Independently archived skills remain archived.'}</p>}
      <div className="row competency-form-actions"><Button ref={cancel} variant="secondary" onClick={guard.requestClose} disabled={busy}>Cancel</Button><Button type="submit" variant={action === 'Delete' ? 'danger' : 'primary'} loading={busy} disabled={blockers.length > 0}>{action} {kind}</Button></div>
    </form>
  </Dialog><DiscardChanges guard={guard} /></>
}
