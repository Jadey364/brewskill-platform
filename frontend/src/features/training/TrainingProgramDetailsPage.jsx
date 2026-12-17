import { DateTime, StatusBadge, Alert, Button, Card, PageHeader, Table, Tabs } from '../../components/ui/index.js'
import UserIdentity from '../../components/UserIdentity.jsx'
import { formatAssignmentTime } from './trainingFormatting.js'
import { useEffect, useState } from 'react'
import { useLocation, useNavigate, useParams } from 'react-router-dom'

import BackButton from '../../app/components/BackButton.jsx'
import { useAuth } from '../auth/useAuth.js'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { GroupedProgramSkills, ReadState } from './TrainingReadComponents.jsx'
import ProgramActions from './ProgramActions.jsx'
import TrainingMaterialsPanel from './TrainingMaterialsPanel.jsx'
import TrainingProgressPanel from './TrainingProgressPanel.jsx'
import { ProgramLearningPanel } from './ProgramLearningPanel.jsx'
import { DeadlineBadge } from './TrainingReadComponents.jsx'
import './training.css'

function Details({ recordId }) {
  const { user } = useAuth(), location = useLocation(), navigate = useNavigate()
  const base = `/workspace/${user.activeRoles[0].toLowerCase()}/training/programs`
  const [success] = useState(() => String(location.state?.createdProgramId) === recordId ? 'created' : String(location.state?.updatedProgramId) === recordId ? 'updated' : null)
  useEffect(() => { if (location.state?.createdProgramId || location.state?.updatedProgramId) navigate(location.pathname, { replace: true, state: null }) }, [navigate, location.pathname, location.state])
  const service = useTrainingService(), read = useTrainingRead(service, 'details', [recordId])
  const [tab, setTab] = useState(() => {
    const selected = new URLSearchParams(location.search).get('tab')
    return ['materials', 'learning'].includes(selected) ? selected : 'overview'
  })
  const [materialVersion, setMaterialVersion] = useState(null)
  const program = read.data && { ...read.data, version: materialVersion ?? read.data.version }
  function updated() { setMaterialVersion(null); read.retry() }
  return <div className="stack stack-lg">
    <div><BackButton to={base} /></div>
    {success && <Alert tone="success">{success === 'created' ? 'Training program created successfully.' : 'Training program updated successfully.'}</Alert>}
    <PageHeader title={program?.name ?? 'Training Program Details'} description={program ? program.description || 'No description provided.' : undefined} actions={program?.canEdit && <Button to={`${base}/${program.id}/edit`}>Edit Program</Button>} />
    <ReadState read={read} label="Loading training program details">{program && <>
      <div className="row"><StatusBadge value={program.status} /><span>Target completion date: <DateTime value={program.targetDate} empty="Not scheduled" /></span><DeadlineBadge deadline={program.deadline} /></div>
      <ProgramActions service={service} program={program} base={base} onUpdated={updated} />
      <Card title="Program Summary"><dl className="training-read-summary"><div><dt>Linked competencies</dt><dd>{program.competencyCount}</dd></div><div><dt>Assigned Baristas</dt><dd>{program.assignedBaristaCount}</dd></div><div><dt>Target completion date</dt><dd><DateTime value={program.targetDate} /></dd></div></dl></Card>
      <Tabs label="Program details" value={tab} onValueChange={setTab} items={[
        { value: 'overview', label: 'Overview', content: <Card title="Program Information"><dl className="training-summary-list"><div><dt>Program identifier</dt><dd>{program.id}</dd></div><div><dt>Created By</dt><dd><UserIdentity user={program.createdBy} compact /></dd></div><div><dt>Responsible Trainer</dt><dd><UserIdentity user={program.assignedTrainer} compact /></dd></div><div><dt>Start Date</dt><dd><DateTime value={program.startDate} empty="Not scheduled" /></dd></div><div><dt>Target Completion Date</dt><dd><DateTime value={program.targetDate} empty="Not scheduled" /></dd></div><div><dt>Actual Completion Date</dt><dd><DateTime value={program.actualCompletionDate} empty="Not completed" /></dd></div><div><dt>Status</dt><dd>{program.status}</dd></div><div><dt>Created at</dt><dd>{formatAssignmentTime(program.createdAt)}</dd></div><div><dt>Updated at</dt><dd>{formatAssignmentTime(program.updatedAt)}</dd></div><div><dt>Version</dt><dd>{program.version}</dd></div></dl></Card> },
        { value: 'competencies', label: 'Competencies', content: <GroupedProgramSkills skills={program.skills} /> },
        { value: 'baristas', label: 'Baristas', content: <Card title="Assigned Baristas"><Table caption="Assigned Baristas" rows={program.baristas} getRowKey={row => row.enrollmentId} columns={[{ key: 'fullName', layout: 'identity', header: 'Barista', rowHeader: true, render: row => <UserIdentity user={row} compact /> }, { key: 'assignedAt', layout: 'timestamp', header: 'Assigned at', render: row => formatAssignmentTime(row.assignedAt) }, { key: 'available', layout: 'nowrap', header: 'Availability', render: row => row.available ? 'Available' : 'Unavailable account' }]} /></Card> },
        { value: 'materials', label: 'Training Materials', content: tab === 'materials' && <TrainingMaterialsPanel service={service} program={program} editable={program.canEdit} onVersion={setMaterialVersion} /> },
        { value: 'learning', label: 'Learning Resources', content: tab === 'learning' && <ProgramLearningPanel program={program} /> },
        { value: 'progress', label: 'Progress', content: tab === 'progress' && <TrainingProgressPanel service={service} programId={program.id} /> },
      ]} />
    </>}</ReadState>
  </div>
}
export default function TrainingProgramDetailsPage() { const { recordId } = useParams(); return <Details key={recordId} recordId={recordId} /> }
