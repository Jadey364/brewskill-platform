import { useState } from 'react'
import { Alert, Button, LoadingSpinner, Select } from '../../components/ui/index.js'
import TrainerSelector from './TrainerSelector.jsx'
import { useTrainingRead } from './useTrainingRead.js'

export default function TrainingProgramFilters({ service, manager, filters, onChange }) {
  const dictionary = useTrainingRead(service, 'dictionary', [])
  const [trainer, setTrainer] = useState(null)
  return <div className="stack">
    <div className="training-filter-grid">
      <Select label="Filter by Status" value={filters.status ?? ''} onChange={event => onChange('status', event.target.value)}><option value="">All statuses</option>{['DRAFT','ACTIVE','COMPLETED','CANCELLED','ARCHIVED'].map(status => <option key={status}>{status}</option>)}</Select>
      <Select label="Filter by Competency" value={filters.skillId ?? ''} disabled={dictionary.loading || Boolean(dictionary.error)} onChange={event => onChange('skillId', event.target.value)}><option value="">All competencies</option>{(dictionary.data ?? []).map(group => <optgroup key={group.id} label={group.name}>{group.skills.map(skill => <option key={skill.id} value={skill.id}>{skill.name}</option>)}</optgroup>)}</Select>
      <Select label="Deadline Status" value={filters.deadline ?? ''} onChange={event => onChange('deadline', event.target.value)}><option value="">All deadlines</option><option value="DUE_SOON">Due soon</option><option value="OVERDUE">Overdue</option><option value="ON_SCHEDULE">On schedule</option><option value="UNSCHEDULED">Unscheduled</option></Select>
    </div>
    {dictionary.loading && <LoadingSpinner label="Loading competency filters" />}
    {dictionary.error && <Alert tone="error"><p>{dictionary.error.message}</p><Button onClick={dictionary.retry}>Retry competency filters</Button></Alert>}
    {manager && <TrainerSelector service={service} selected={filters.trainerId ? trainer : null} onChange={person => { setTrainer(person); onChange('trainerId', person?.id ?? '') }} label="Filter by Responsible Trainer" required={false} placeholder="All trainers" />}
  </div>
}
