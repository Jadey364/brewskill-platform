import { useEffect, useRef, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { Alert, Button, Dialog, LoadingSpinner, PageHeader } from '../../components/ui/index.js'
import BackButton from '../../app/components/BackButton.jsx'
import { useAuth } from '../auth/useAuth.js'
import AccessDenied from '../auth/AccessDenied.jsx'
import TrainingProgramForm from './TrainingProgramForm.jsx'
import { ReadState } from './TrainingReadComponents.jsx'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import './training.css'

function EditForm({ program, service, user, parent, onReload, pending, setPending }) {
  const dictionary = useTrainingRead(service, 'dictionary', [])
  const navigate = useNavigate()
  const submitting = useRef(false)
  const [saved, setSaved] = useState(false)
  const active = useRef(true)
  useEffect(() => { active.current = true; return () => { active.current = false } }, [])
  const [failure, setFailure] = useState(null), [confirmReload, setConfirmReload] = useState(false)
  async function save(input) {
    if (submitting.current || saved) return
    submitting.current = true; setPending(true); setFailure(null)
    try {
      const updated = await service.update(program.id, { ...input, version: input.version ?? program.version })
      if (!active.current) return
      setSaved(true)
      navigate(parent, { replace: true, state: { updatedProgramId: updated.id } })
    } catch (error) {
      if (active.current) setFailure({ message: error.message, conflict: error.status === 409, ambiguous: ['NETWORK_ERROR', 'INVALID_RESPONSE'].includes(error.code) || error.status >= 500 })
    } finally { submitting.current = false; if (active.current) setPending(false) }
  }
  return <>
    {saved ? <LoadingSpinner label="Opening updated training program" /> : <>
      {failure && <Alert tone="error" title="Changes could not be confirmed"><p>{failure.message}</p>
        {failure.ambiguous && <p>The update may already have been saved. Review the current program before submitting again. This request will not be retried automatically.</p>}
        <div className="row"><Button variant="secondary" to={parent} target="_blank" rel="noopener noreferrer">Review current program in a new tab</Button>{failure.conflict && <Button variant="secondary" onClick={() => setConfirmReload(true)}>Reload latest version</Button>}</div>
      </Alert>}
      <TrainingProgramForm user={user} service={service} initialProgram={program}
        initialValues={{ name: program.name, description: program.description, targetDate: program.targetDate ?? '', startDate: program.startDate ?? '', trainer: program.assignedTrainer, skillIds: program.skills.map(skill => skill.skillId), baristas: program.baristas.map(item => ({ ...item, id: item.userId })) }}
        groups={dictionary.data ?? []} dictionaryLoading={dictionary.loading} dictionaryError={dictionary.error?.message} onRetryDictionary={dictionary.retry}
        pending={pending} onSubmit={save} onCancel={() => navigate(parent)} submitLabel="Save Changes" />
    </>}
    <Dialog open={confirmReload} title="Reload current program?" description="Reloading discards your unsaved changes and loads the latest version. You can cancel to keep your draft." onClose={() => setConfirmReload(false)}
      footer={<><Button variant="secondary" onClick={() => setConfirmReload(false)}>Keep editing</Button><Button onClick={() => { setConfirmReload(false); onReload() }}>Discard draft and reload</Button></>} />
  </>
}

function EditContent({ user, recordId }) {
  const service = useTrainingService()
  const [pending, setPending] = useState(false)
  const read = useTrainingRead(service, 'details', [recordId])
  const parent = `/workspace/${user.activeRoles[0].toLowerCase()}/training/programs/${encodeURIComponent(recordId)}`
  return <div className="stack stack-lg">
    <PageHeader title="Edit Training Program" description="Update program information, competencies and Barista assignments." actions={<BackButton to={parent} disabled={pending} />} />
    <ReadState read={read} label="Loading training program for editing">{read.data && (read.data.canEdit
      ? <EditForm key={`${read.data.id}:${read.data.version}`} program={read.data} service={service} user={user} parent={parent} onReload={read.retry} pending={pending} setPending={setPending} />
      : <AccessDenied />)}</ReadState>
  </div>
}

export default function TrainingProgramEditPage() {
  const { user } = useAuth(), { recordId } = useParams()
  if (!user || !['TRAINER', 'MANAGER'].includes(user.activeRoles[0])) return <AccessDenied />
  return <EditContent key={recordId} user={user} recordId={recordId} />
}
