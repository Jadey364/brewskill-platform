import { useState } from 'react'
import { Alert, Button, EmptyState, Input, LoadingSpinner, Select } from '../../components/ui/index.js'
import { useTrainingRead } from './useTrainingRead.js'

export default function TrainerSelector({ service, selected, onChange, error, label = 'Responsible Trainer', required = true, placeholder = 'Select a Trainer' }) {
  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)
  const read = useTrainingRead(service, 'options', ['trainers', { page, size: 50, search }])
  const items = read.data?.items ?? []
  const options = selected && !items.some(item => item.id === selected.id) ? [selected, ...items] : items
  return <div className="stack">
    <Input label="Search Trainers" value={search} maxLength={254} onChange={event => { setSearch(event.target.value); setPage(0) }} placeholder="Name or email" />
    <Select label={label} required={required} value={selected?.id ?? ''} error={error} onChange={event => onChange(options.find(item => String(item.id) === event.target.value) ?? null)}>
      <option value="">{placeholder}</option>{options.map(item => <option key={item.id} value={item.id}>{item.fullName}{item.email ? ` (${item.email})` : ''}</option>)}
    </Select>
    {read.loading ? <LoadingSpinner label="Loading eligible Trainers" /> : read.error ? <Alert tone="error"><p>{read.error.message}</p><Button variant="secondary" onClick={read.retry}>Retry Trainer search</Button></Alert> : <>
      {items.length === 0 && <EmptyState title="No eligible Trainers found" description="Try another search or return to an earlier page." />}
      <div className="row training-pagination"><Button variant="secondary" disabled={page === 0} onClick={() => setPage(value => value - 1)}>Previous Trainers</Button><span>Page {page + 1} of {Math.max(1, read.data.totalPages)}</span><Button variant="secondary" disabled={page + 1 >= read.data.totalPages} onClick={() => setPage(value => value + 1)}>Next Trainers</Button></div>
    </>}
  </div>
}
