import { DateTime, StatusBadge, Button, Card, EmptyState, Input, PageHeader, Select, Table } from '../../components/ui/index.js'
import UserIdentity from '../../components/UserIdentity.jsx'
import { useState } from 'react'

import { useAuth } from '../auth/useAuth.js'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { PageSize, Pagination, ReadState } from './TrainingReadComponents.jsx'
import TrainingProgramFilters from './TrainingProgramFilters.jsx'
import { DeadlineBadge } from './TrainingReadComponents.jsx'
import './training.css'

export default function TrainingProgramsPage() {
  const { user } = useAuth()
  const base = `/workspace/${user.activeRoles[0].toLowerCase()}/training/programs`
  const service = useTrainingService()
  const [search, setSearch] = useState(''), [page, setPage] = useState(0), [size, setSize] = useState(50)
  const [filters, setFilters] = useState({}), [showFilters, setShowFilters] = useState(false)
  const read = useTrainingRead(service, 'list', [{ page, size, search, ...filters }])
  function filter(key, value) { setFilters(previous => { const next = { ...previous }; if (value === '') delete next[key]; else next[key] = value; return next }); setPage(0) }
  const hasFilters = search.trim() || Object.keys(filters).length > 0
  return <div className="stack stack-lg">
    <PageHeader title="Training Programs" description="Manage competency-based training programs and Barista assignments." actions={<Button to={`${base}/new`}>New Program</Button>} />
    {read.data?.statistics && <div className="training-statistics metric-grid metric-grid--four" aria-label="Authorized program statistics">{[['Total programs','total'],['Active','active'],['Drafts','drafts'],['Overdue','overdue']].map(([label,key]) => <Card key={key}><span className="text-small text-muted">{label}</span><strong>{read.data.statistics[key]}</strong></Card>)}</div>}
    <Card><div className="stack">
      <div className="training-list-controls"><Input label="Search programs" type="search" placeholder="Program name or description" maxLength={254} value={search} onChange={event => { setSearch(event.target.value); setPage(0) }} /><PageSize size={size} onChange={value => { setSize(value); setPage(0) }} /></div>
      <div className="row training-pagination"><Button variant="secondary" aria-expanded={showFilters} onClick={() => setShowFilters(value => !value)}>Filters</Button><Select label="Sort programs" value={filters.sort ?? 'ID'} onChange={event => filter('sort', event.target.value)}><option value="ID">Original order</option><option value="NAME">Program name</option><option value="CREATED_DATE">Created date</option><option value="DEADLINE">Deadline</option></Select><Select label="Sort direction" value={filters.direction ?? 'ASC'} onChange={event => filter('direction', event.target.value)}><option value="ASC">Ascending</option><option value="DESC">Descending</option></Select><Button variant="ghost" disabled={!hasFilters} onClick={() => { setFilters({}); setSearch(''); setPage(0) }}>Reset filters</Button></div>
      {showFilters && <TrainingProgramFilters service={service} manager={user.activeRoles[0] === 'MANAGER'} filters={filters} onChange={filter} />}
      <ReadState read={read}>{read.data && <>
        {read.data.items.length ? <Table caption="Training programs" rows={read.data.items} columns={[
          { key: 'name', layout: 'text', header: 'Program', rowHeader: true }, { key: 'assignedTrainer', layout: 'identity', header: 'Responsible Trainer', render: row => <UserIdentity user={row.assignedTrainer} compact /> }, { key: 'status', layout: 'nowrap', header: 'Status', render: row => <StatusBadge value={row.status} /> }, { key: 'targetDate', layout: 'date', header: 'Target Date', render: row => <span><DateTime value={row.targetDate} empty="Not scheduled" /><DeadlineBadge deadline={row.deadline} /></span> }, { key: 'competencyCount', layout: 'number', header: 'Competencies' }, { key: 'assignedBaristaCount', layout: 'number', header: 'Assigned Baristas' }, { key: 'actions', layout: 'actions', header: 'Actions', render: row => <div className="row"><Button variant="ghost" to={`${base}/${row.id}`} aria-label={`View Details for ${row.name}`}>View Details</Button>{row.canEdit && <Button variant="ghost" to={`${base}/${row.id}/edit`} aria-label={`Edit Program ${row.name}`}>Edit Program</Button>}</div> },
        ]} /> : <EmptyState title={hasFilters ? 'No matching training programs' : page > 0 ? 'No programs on this page' : 'No training programs yet.'} description={hasFilters ? 'Try another program name or description, or reset the filters.' : page > 0 ? 'Return to an earlier page.' : 'Create your first training program by selecting competency skills and assigning Baristas.'} />}
        <Pagination data={read.data} page={page} onPage={setPage} />
      </>}</ReadState>
    </div></Card>
  </div>
}
