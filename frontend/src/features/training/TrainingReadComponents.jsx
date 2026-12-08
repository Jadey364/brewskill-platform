import { Alert, Badge, Button, Card, EmptyState, LoadingSpinner, Select } from '../../components/ui/index.js'

export function ReadState({ read, children, label = 'Loading training programs' }) {
  if (read.loading) return <LoadingSpinner label={label} />
  if (read.error?.status === 404) return <EmptyState title="Training program not found" description="This program is unavailable or you do not have access to it." />
  if (read.error) return <Alert tone="error" title="Training information could not be loaded"><p>{read.error.message}</p><Button variant="secondary" onClick={read.retry}>Retry</Button></Alert>
  return children
}
export function PageSize({ size, onChange }) {
  return <Select label="Programs per page" value={size} onChange={event => onChange(Number(event.target.value))}>{[10,25,50,100].map(value => <option key={value} value={value}>{value}</option>)}</Select>
}
export function Pagination({ data, page, onPage, label = 'programs' }) {
  return <nav className="row training-pagination" aria-label={`${label} pagination`}><Button variant="secondary" disabled={page === 0} onClick={() => onPage(page - 1)}>Previous {label}</Button><span>Page {page + 1} of {Math.max(1, data.totalPages)} · {data.totalElements} total</span><Button variant="secondary" disabled={page + 1 >= data.totalPages} onClick={() => onPage(page + 1)}>Next {label}</Button></nav>
}
export function GroupedProgramSkills({ skills }) {
  const groups = new Map()
  for (const skill of skills) { if (!groups.has(skill.groupId)) groups.set(skill.groupId, { name: skill.groupName, skills: [] }); groups.get(skill.groupId).skills.push(skill) }
  return <div className="stack">{[...groups].map(([id, group]) => <Card key={id} title={group.name}><ul className="training-read-skills">{group.skills.map(skill => <li key={skill.skillId}><strong>{skill.name}</strong><span className="text-small text-muted">Skill ID {skill.skillId}</span></li>)}</ul></Card>)}</div>
}

export function DeadlineBadge({ deadline }) {
  if (!deadline) return null
  const labels = { OVERDUE: 'Overdue', DUE_SOON: 'Due soon', ON_SCHEDULE: 'On schedule', UNSCHEDULED: 'Unscheduled' }
  return <span className="training-deadline"><Badge tone={deadline.status === 'OVERDUE' ? 'error' : deadline.status === 'DUE_SOON' ? 'warning' : deadline.status === 'ON_SCHEDULE' ? 'success' : 'neutral'}>{labels[deadline.status]}</Badge>{deadline.remainingDays != null && <span className="text-small text-muted">{deadline.remainingDays < 0 ? `${Math.abs(deadline.remainingDays)} days overdue` : `${deadline.remainingDays} days remaining`}</span>}</span>
}
