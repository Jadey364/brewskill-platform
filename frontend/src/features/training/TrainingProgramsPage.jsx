import { useState } from 'react'
import { Button, Card, EmptyState, Input, PageHeader, Table } from '../../components/ui/index.js'
import { useAuth } from '../auth/useAuth.js'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { PageSize, Pagination, ReadState } from './TrainingReadComponents.jsx'
import './training.css'

export default function TrainingProgramsPage() {
  const { user } = useAuth()
  const base = `/workspace/${user.activeRoles[0].toLowerCase()}/training/programs`
  const service = useTrainingService()
  const [search, setSearch] = useState(''), [page, setPage] = useState(0), [size, setSize] = useState(50)
  const read = useTrainingRead(service, 'list', [{ page, size, search }])
  return <div className="stack stack-lg">
    <PageHeader title="Training Programs" description="Manage competency-based training programs and Barista assignments." actions={<Button to={`${base}/new`}>New Program</Button>} />
    <Card><div className="stack">
      <div className="training-list-controls"><Input label="Search programs" type="search" placeholder="Program name or description" maxLength={254} value={search} onChange={event => { setSearch(event.target.value); setPage(0) }} /><PageSize size={size} onChange={value => { setSize(value); setPage(0) }} /></div>
      <ReadState read={read}>{read.data && <>
        {read.data.items.length ? <Table caption="Training programs" rows={read.data.items} columns={[
          { key: 'name', header: 'Program', rowHeader: true }, { key: 'targetDate', header: 'Target Date' }, { key: 'competencyCount', header: 'Competencies' }, { key: 'assignedBaristaCount', header: 'Assigned Baristas' }, { key: 'actions', header: 'Actions', render: row => <div className="row"><Button variant="ghost" to={`${base}/${row.id}`} aria-label={`View Details for ${row.name}`}>View Details</Button>{row.canEdit && <Button variant="ghost" to={`${base}/${row.id}/edit`} aria-label={`Edit Program ${row.name}`}>Edit Program</Button>}</div> },
        ]} /> : <EmptyState title={search.trim() ? 'No matching training programs' : page > 0 ? 'No programs on this page' : 'No training programs yet.'} description={search.trim() ? 'Try another program name or description.' : page > 0 ? 'Return to an earlier page.' : 'Create your first training program by selecting competency skills and assigning Baristas.'} />}
        <Pagination data={read.data} page={page} onPage={setPage} />
      </>}</ReadState>
    </div></Card>
  </div>
}
