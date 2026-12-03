import { formatAssignmentTime } from './trainingFormatting.js'
import { useParams } from 'react-router-dom'
import { Badge, Card, PageHeader } from '../../components/ui/index.js'
import BackButton from '../../app/components/BackButton.jsx'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { GroupedProgramSkills, ReadState } from './TrainingReadComponents.jsx'
import './training.css'

export default function MyTrainingProgramDetailsPage() {
  const { recordId } = useParams(), service = useTrainingService()
  const read = useTrainingRead(service, 'myDetails', [recordId]), program = read.data
  const base = '/workspace/barista/training/assigned-programs'
  return <div className="stack stack-lg"><div><BackButton to={base} /></div>
    <PageHeader title={program?.name ?? 'My Program Details'} description={program ? program.description || 'No description provided.' : undefined} />
    <ReadState read={read} label="Loading assigned program details">{program && <>
      <Badge tone="success">{program.status}</Badge>
      <Card title="Program Information"><dl className="training-summary-list"><div><dt>Responsible Trainer</dt><dd>{program.assignedTrainer.fullName}</dd></div><div><dt>Target Completion Date</dt><dd>{program.targetDate}</dd></div><div><dt>Required competencies</dt><dd>{program.competencyCount}</dd></div><div><dt>Your assignment date</dt><dd>{formatAssignmentTime(program.assignment.assignedAt)}</dd></div></dl></Card>
      <h2>Required Competencies</h2><GroupedProgramSkills skills={program.skills} />
    </>}</ReadState>
  </div>
}
