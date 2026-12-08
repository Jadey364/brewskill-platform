import { DateTime, StatusBadge, Button, Card, EmptyState, Input, PageHeader } from '../../components/ui/index.js'
import UserIdentity from '../../components/UserIdentity.jsx'
import { formatAssignmentTime } from './trainingFormatting.js'
import { useState } from 'react'

import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { DeadlineBadge, PageSize, Pagination, ReadState } from './TrainingReadComponents.jsx'
import { ProgressIndicator } from './TrainingProgressPanel.jsx'
import TrainingNotifications from './TrainingNotifications.jsx'
import './training.css'

export default function MyTrainingProgramsPage() {
  const service = useTrainingService()
  const [notifications, setNotifications] = useState(false)
  const [search, setSearch] = useState(''), [page, setPage] = useState(0), [size, setSize] = useState(50)
  const read = useTrainingRead(service, 'myPrograms', [{ page, size, search }])
  const base = '/workspace/barista/training/assigned-programs'
  return <div className="stack stack-lg">
    <PageHeader title="My Training Programs" description="View your assigned programs and required competencies." actions={<Button variant="secondary" onClick={() => setNotifications(true)}>Notifications</Button>} />
    <Card title="Assigned Programs"><div className="stack">
      <div className="training-list-controls"><Input label="Search assigned programs" type="search" maxLength={254} value={search} onChange={event => { setSearch(event.target.value); setPage(0) }} /><PageSize size={size} onChange={value => { setSize(value); setPage(0) }} /></div>
      <ReadState read={read}>{read.data && <>
        <div className="training-program-cards">{read.data.items.map(program => <Card key={program.id} title={program.name} description={program.description}><div className="stack"><StatusBadge value={program.status} /><p>{program.competencyCount} required competencies · {program.materialCount} theory materials</p><ProgressIndicator value={program.progressPercentage} label={`Personal progress for ${program.name}`} /><p>Start date: <DateTime value={program.startDate} empty="Not scheduled" /></p><p>Target completion date: <DateTime value={program.targetDate} /></p><DeadlineBadge deadline={program.deadline} /><p>Responsible Trainer: <UserIdentity user={program.assignedTrainer} compact /></p><p>Assigned to you: <time dateTime={program.assignment.assignedAt}>{formatAssignmentTime(program.assignment.assignedAt)}</time></p><Button to={`${base}/${program.id}`} aria-label={`View Details for ${program.name}`}>View Details</Button>{program.canSubmitEvidence && <Button variant="secondary" to={`${base}/${program.id}?tab=skills`}>Continue Training</Button>}</div></Card>)}</div>
        {!read.data.items.length && <EmptyState title={search.trim() ? 'No matching assigned programs' : page > 0 ? 'No programs on this page' : 'No assigned training programs yet.'} description={search.trim() ? 'Try another search.' : 'Your Trainer or Manager will assign programs when available.'} />}
        <Pagination data={read.data} page={page} onPage={setPage} />
      </>}</ReadState>
    </div></Card>
    {notifications && <TrainingNotifications service={service} onClose={() => setNotifications(false)} />}
  </div>
}
