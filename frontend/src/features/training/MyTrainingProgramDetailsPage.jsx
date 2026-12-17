import { DateTime, StatusBadge, Card, PageHeader, Tabs } from '../../components/ui/index.js'
import UserIdentity from '../../components/UserIdentity.jsx'
import { formatAssignmentTime } from './trainingFormatting.js'
import { useState } from 'react'
import { useParams, useSearchParams } from 'react-router-dom'

import BackButton from '../../app/components/BackButton.jsx'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { DeadlineBadge, GroupedProgramSkills, ReadState } from './TrainingReadComponents.jsx'
import TrainingMaterialsPanel from './TrainingMaterialsPanel.jsx'
import TrainingProgressPanel from './TrainingProgressPanel.jsx'
import { AssignedLearningPanel } from './ProgramLearningPanel.jsx'
import './training.css'

export default function MyTrainingProgramDetailsPage() {
  const { recordId } = useParams(), service = useTrainingService()
  const read = useTrainingRead(service, 'myDetails', [recordId]), program = read.data
  const base = '/workspace/barista/training/assigned-programs'
  const [query] = useSearchParams()
  const [tab, setTab] = useState(() => ['skills', 'learning'].includes(query.get('tab')) ? query.get('tab') : 'overview')
  return <div className="stack stack-lg"><div><BackButton to={base} /></div>
    <PageHeader title={program?.name ?? 'My Program Details'} description={program ? program.description || 'No description provided.' : undefined} />
    <ReadState read={read} label="Loading assigned program details">{program && <>
      <StatusBadge value={program.status} />
      <DeadlineBadge deadline={program.deadline} />
      <Tabs label="My training program" value={tab} onValueChange={setTab} items={[
      { value: 'overview', label: 'Overview', content: <Card title="Program Information"><dl className="training-summary-list"><div><dt>Responsible Trainer</dt><dd><UserIdentity user={program.assignedTrainer} compact /></dd></div><div><dt>Start Date</dt><dd><DateTime value={program.startDate} empty="Not scheduled" /></dd></div><div><dt>Target Completion Date</dt><dd><DateTime value={program.targetDate} /></dd></div><div><dt>Required competencies</dt><dd>{program.competencyCount}</dd></div><div><dt>Your assignment date</dt><dd>{formatAssignmentTime(program.assignment.assignedAt)}</dd></div></dl></Card>
      },
      { value: 'skills', label: 'Required Skills', content: tab === 'skills' && <div className="stack"><h2>Required Competencies</h2><GroupedProgramSkills skills={program.skills} /><TrainingProgressPanel service={service} programId={program.id} self canSubmit={program.canSubmitEvidence} /></div> },
      { value: 'materials', label: 'Training Materials', content: tab === 'materials' && <TrainingMaterialsPanel service={service} program={program} /> },
      { value: 'learning', label: 'Online Learning', content: tab === 'learning' && <AssignedLearningPanel programId={program.id} /> },
      ]} />
    </>}</ReadState>
  </div>
}
