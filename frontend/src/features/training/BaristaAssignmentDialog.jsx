import { useRef, useState } from 'react'
import { Alert, Button, Checkbox, Dialog, EmptyState, Input, LoadingSpinner } from '../../components/ui/index.js'
import { useTrainingRead } from './useTrainingRead.js'

export default function BaristaAssignmentDialog({ service, selected, onConfirm, onCancel, protectedIds = [], editing = false }) {
  const [draft, setDraft] = useState(() => new Map(selected.map(item => [item.id, item])))
  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)
  const focus = useRef(null)
  const read = useTrainingRead(service, 'options', ['baristas', { page, size: 50, search }])
  function toggle(item, checked) { if (!checked && protectedIds.includes(item.id)) return; setDraft(previous => { const next = new Map(previous); if (checked) next.set(item.id, item); else next.delete(item.id); return next }) }
  return <Dialog open title="Assign Baristas" description={editing ? 'Select eligible Baristas. Changes are saved only with Save Changes; protected assignments must remain.' : 'Select existing eligible Baristas. Assignments are saved only when you create the program.'} initialFocusRef={focus} onClose={onCancel} footer={<><Button variant="secondary" onClick={onCancel}>Cancel selection</Button><Button onClick={() => onConfirm([...draft.values()])}>Confirm selection</Button></>}>
    <div className="stack">
      <Input ref={focus} label="Search Baristas" value={search} maxLength={254} onChange={event => { setSearch(event.target.value); setPage(0) }} placeholder="Name or email" />
      <p>{draft.size} Baristas selected</p>
      {read.loading ? <LoadingSpinner label="Loading eligible Baristas" /> : read.error ? <Alert tone="error"><p>{read.error.message}</p><Button variant="secondary" onClick={read.retry}>Retry Barista search</Button></Alert> : <>
        {read.data.items.length === 0 ? <EmptyState title="No eligible Baristas found" description="Try another search or return to an earlier page." /> : <div className="training-option-list">{read.data.items.map(item => <Checkbox key={item.id} label={item.fullName} hint={protectedIds.includes(item.id) ? 'Required by historical training references.' : item.email || 'Email not provided'} checked={draft.has(item.id)} disabled={protectedIds.includes(item.id) || !draft.has(item.id) && draft.size >= 1000} onChange={event => toggle(item, event.target.checked)} />)}</div>}
        <div className="row training-pagination"><Button variant="secondary" disabled={page === 0} onClick={() => setPage(value => value - 1)}>Previous Baristas</Button><span>Page {page + 1} of {Math.max(1, read.data.totalPages)} · {read.data.totalElements} eligible</span><Button variant="secondary" disabled={page + 1 >= read.data.totalPages} onClick={() => setPage(value => value + 1)}>Next Baristas</Button></div>
      </>}
    </div>
  </Dialog>
}
