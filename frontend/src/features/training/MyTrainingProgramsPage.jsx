import { formatAssignmentTime } from './trainingFormatting.js'
import { useState } from 'react'
import { Badge, Button, Card, EmptyState, Input, PageHeader } from '../../components/ui/index.js'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { PageSize, Pagination, ReadState } from './TrainingReadComponents.jsx'
import './training.css'

export default function MyTrainingProgramsPage() {
  const service = useTrainingService()
  const [search, setSearch] = useState(''), [page, setPage] = useState(0), [size, setSize] = useState(50)
  const read = useTrainingRead(service, 'myPrograms', [{ page, size, search }])
  const base = '/workspace/barista/training/assigned-programs'
  return <div className="stack stack-lg">
    <PageHeader title="My Training Programs" description="View your assigned programs and required competencies." />
    <Card title="Assigned Programs"><div className="stack">
      <div className="training-list-controls"><Input label="Search assigned programs" type="search" maxLength={254} value={search} onChange={event => { setSearch(event.target.value); setPage(0) }} /><PageSize size={size} onChange={value => { setSize(value); setPage(0) }} /></div>
      <ReadState read={read}>{read.data && <>
        <div className="training-program-cards">{read.data.items.map(program => <Card key={program.id} title={program.name} description={program.description}><div className="stack"><Badge tone="success">{program.status}</Badge><p>{program.competencyCount} required competencies</p><p>Target completion date: {program.targetDate}</p><p>Responsible Trainer: {program.assignedTrainer.fullName}</p><p>Assigned to you: <time dateTime={program.assignment.assignedAt}>{formatAssignmentTime(program.assignment.assignedAt)}</time></p><Button to={`${base}/${program.id}`} aria-label={`View Details for ${program.name}`}>View Details</Button></div></Card>)}</div>
        {!read.data.items.length && <EmptyState title={search.trim() ? 'No matching assigned programs' : page > 0 ? 'No programs on this page' : 'No assigned training programs yet.'} description={search.trim() ? 'Try another search.' : 'Your Trainer or Manager will assign programs when available.'} />}
        <Pagination data={read.data} page={page} onPage={setPage} />
      </>}</ReadState>
    </div></Card>
  </div>
}
