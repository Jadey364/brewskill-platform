import { useRef, useState } from 'react'
import useUnsavedForm from './useUnsavedForm.js'
import DiscardChanges from './DiscardChanges.jsx'
import { Alert, Button, Dialog, Input, Textarea } from '../../components/ui/index.js'

export default function GroupDialog({ group, onClose, onSave }) {
  const [name, setName] = useState(group?.name ?? '')
  const [description, setDescription] = useState(group?.description ?? '')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [nameError, setNameError] = useState('')
  const pending = useRef(false)
  const firstInput = useRef(null)
  const dirty = name !== (group?.name ?? '') || description !== (group?.description ?? '')
  const guard = useUnsavedForm(dirty, busy, onClose)
  async function submit(event) {
    event.preventDefault()
    if (pending.current) return
    if (!name.trim()) { setNameError('Group Name is required.'); firstInput.current?.focus(); return }
    pending.current = true; setBusy(true); setError(''); setNameError('')
    try { await onSave({ name: name.trim(), description: description.trim(), ...(group ? { version: group.version } : {}) }) }
    catch (failure) { if (failure.code === 'DUPLICATE_NAME') setNameError(failure.message); else setError(failure.message || 'The competency group could not be saved.') }
    finally { pending.current = false; setBusy(false) }
  }
  return <><Dialog open title={group ? 'Edit Competency Group' : 'New Competency Group'} onClose={guard.requestClose} initialFocusRef={firstInput}>
    <form className="stack" onSubmit={submit} noValidate aria-busy={busy}>
      {error && <Alert tone="error">{error}</Alert>}
      <Input ref={firstInput} label="Group Name" required maxLength={200} value={name} error={nameError} onChange={event => setName(event.target.value)} disabled={busy} />
      <Textarea label="Description" maxLength={2000} rows={4} value={description} onChange={event => setDescription(event.target.value)} disabled={busy} />
      <div className="row competency-form-actions"><Button variant="secondary" onClick={guard.requestClose} disabled={busy}>Cancel</Button><Button type="submit" loading={busy}>Save</Button></div>
    </form>
  </Dialog><DiscardChanges guard={guard} /></>
}

