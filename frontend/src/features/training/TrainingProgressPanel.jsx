import UserIdentity from '../../components/UserIdentity.jsx'
import { useState } from 'react'
import { Alert, Button, Card, EmptyState, Table } from '../../components/ui/index.js'
import { Pagination, ReadState } from './TrainingReadComponents.jsx'
import { useTrainingRead } from './useTrainingRead.js'

export function ProgressIndicator({ value, label = 'Assessment progress' }) {
  return value == null ? <span className="text-muted">Progress unavailable</span> : <div className="stack"><span>{Math.round(value)}% assessed</span><progress className="training-progress" aria-label={label} max="100" value={value}>{Math.round(value)}%</progress></div>
}
export default function TrainingProgressPanel({ service, programId, self = false, canSubmit = false }) {
  const read = useTrainingRead(service, 'progress', [programId])
  const [page, setPage] = useState(0)
  const people = read.data?.baristas ?? []
  return <div className="stack">
    <p>Progress measures completed assessments of required skills. It does not indicate competency achievement or certificate eligibility.</p>
    <ReadState read={read} label="Loading assessment progress">{read.data && <>
      {!read.data.available && <Alert tone="warning">Progress is unavailable because required competencies are missing or unavailable. Historical assessment records are preserved.</Alert>}
      {!self && <Card title="Training Progress"><dl className="training-read-summary">{[['Assigned Baristas',read.data.totalBaristas],['Completed assessments',read.data.completedBaristas],['In progress',read.data.inProgressBaristas],['Not started',read.data.notStartedBaristas]].map(([label,value]) => <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}</dl><ProgressIndicator value={read.data.overallPercentage} label="Overall assessment progress" /></Card>}
      {read.data.baristas.length === 0 && <EmptyState title="No assigned Baristas" description="Assign eligible Baristas before publishing this program." />}
      {!self && people.length > 0 && <Card title="Barista Assessment Progress"><Table caption="Barista assessment progress" rows={people.slice(page * 25, (page + 1) * 25)} getRowKey={row => row.userId} columns={[{ key: 'fullName', layout: 'identity', header: 'Barista', rowHeader: true, render: row => <UserIdentity user={row} compact /> }, { key: 'assessedSkills', layout: 'number', header: 'Assessed skills' }, { key: 'pendingSkills', layout: 'number', header: 'Pending assessment' }, { key: 'remainingSkills', layout: 'number', header: 'Remaining skills' }, { key: 'percentage', header: 'Progress', render: row => <ProgressIndicator value={row.percentage} label={`Assessment progress for ${row.fullName}`} /> }]} /><Pagination data={{ totalElements: people.length, totalPages: Math.ceil(people.length / 25) }} page={page} onPage={setPage} label="Baristas" /></Card>}
      {self && people.map(person => <Card key={person.userId} title={self ? 'My Assessment Progress' : person.fullName}><div className="stack"><ProgressIndicator value={person.percentage} label={`Assessment progress for ${person.fullName}`} /><p>{person.assessedSkills} assessed · {person.pendingSkills} pending assessment · {person.remainingSkills} remaining</p><Table caption={self ? 'My required skills' : `Required skills for ${person.fullName}`} rows={person.skills} getRowKey={row => row.programSkillId} columns={[{ key: 'name', layout: 'text', header: 'Required skill', rowHeader: true }, { key: 'status', layout: 'nowrap', header: 'Assessment status', render: row => ({ ASSESSED: 'Assessed', PENDING_ASSESSMENT: 'Pending assessment', NOT_STARTED: 'Not started', UNAVAILABLE: 'Unavailable competency' })[row.status] ?? 'Unavailable' }, ...(self ? [{ key: 'action', layout: 'actions', header: 'Training', render: row => canSubmit && row.status !== 'UNAVAILABLE' ? <Button variant="ghost" to={`/workspace/barista/practice/submit?${new URLSearchParams({ programId, skillId: row.skillId })}`}>Submit Evidence for {row.name}</Button> : <span className="text-muted">New submissions unavailable</span> }] : [])]} /></div></Card>)}
    </>}</ReadState>
  </div>
}
