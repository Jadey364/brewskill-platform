import UserIdentity from '../../components/UserIdentity.jsx'
import { userIdentityLabel } from '../../components/userIdentityLabel.js'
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
  const items = read.data?.items ?? []
  const allSelected = items.length > 0 && items.every(item => draft.has(item.id))
  const added = [...draft.values()].filter(item => !selected.some(original => original.id === item.id))
  const removed = selected.filter(item => !draft.has(item.id))
  function selectPage(checked) {
    setDraft(previous => {
      const next = new Map(previous)
      for (const item of items) {
        if (checked && next.size < 1000) next.set(item.id, item)
        else if (!checked && !protectedIds.includes(item.id)) next.delete(item.id)
      }
      return next
    })
  }
  return <Dialog open title="Assign Baristas" description={editing ? 'Select eligible Baristas. Changes are saved only with Save Changes; protected assignments must remain.' : 'Select existing eligible Baristas. Assignments are saved only when you create the program.'} initialFocusRef={focus} onClose={onCancel} footer={<><Button variant="secondary" onClick={onCancel}>Cancel selection</Button><Button onClick={() => onConfirm([...draft.values()])}>Confirm selection</Button></>}>
    <div className="stack">
      <Input ref={focus} label="Search Baristas" value={search} maxLength={254} onChange={event => { setSearch(event.target.value); setPage(0) }} placeholder="Full name or username" />
      <p aria-live="polite">{draft.size} Baristas selected</p>
      {(added.length > 0 || removed.length > 0) && <div className="stack"><p>{added.length} additions · {removed.length} removals</p>{removed.length > 0 && <Alert tone="warning">Removing existing assignments retires them when you save the program. Historical references may prevent removal.</Alert>}</div>}
      {items.length > 0 && !read.loading && !read.error && <Checkbox label="Select all eligible results on this page" checked={allSelected} aria-checked={!allSelected && items.some(item => draft.has(item.id)) ? 'mixed' : allSelected} ref={node => { if (node) node.indeterminate = !allSelected && items.some(item => draft.has(item.id)) }} onChange={event => selectPage(event.target.checked)} />}

      {read.loading ? <LoadingSpinner label="Loading eligible Baristas" /> : read.error ? <Alert tone="error"><p>{read.error.message}</p><Button variant="secondary" onClick={read.retry}>Retry Barista search</Button></Alert> : <>
        {read.data.items.length === 0 ? <EmptyState title="No eligible Baristas found" description="Try another search or return to an earlier page." /> : <div className="training-option-list">{read.data.items.map(item => <Checkbox key={item.id} label={<UserIdentity user={item} compact />} aria-label={userIdentityLabel(item)} hint={protectedIds.includes(item.id) ? 'Required by historical training references.' : item.activeProgramCount == null ? undefined : `${item.activeProgramCount} active programs in your scope`} checked={draft.has(item.id)} disabled={protectedIds.includes(item.id) || !draft.has(item.id) && draft.size >= 1000} onChange={event => toggle(item, event.target.checked)} />)}</div>}
        <div className="row training-pagination"><Button variant="secondary" disabled={page === 0} onClick={() => setPage(value => value - 1)}>Previous Baristas</Button><span>Page {page + 1} of {Math.max(1, read.data.totalPages)} · {read.data.totalElements} eligible</span><Button variant="secondary" disabled={page + 1 >= read.data.totalPages} onClick={() => setPage(value => value + 1)}>Next Baristas</Button></div>
      </>}
    </div>
  </Dialog>
}
