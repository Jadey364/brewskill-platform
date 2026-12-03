import { useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Alert, Button, LoadingSpinner, PageHeader } from '../../components/ui/index.js'
import { useAuth } from '../auth/useAuth.js'
import AccessDenied from '../auth/AccessDenied.jsx'
import BackButton from '../../app/components/BackButton.jsx'
import TrainingProgramForm from './TrainingProgramForm.jsx'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import './training.css'

function CreateContent({ user }) {
  const service = useTrainingService()
  const navigate = useNavigate()
  const base = `/workspace/${user.activeRoles[0].toLowerCase()}/training/programs`
  const dictionary = useTrainingRead(service, 'dictionary', [])
  const [pending, setPending] = useState(false)
  const submitting = useRef(false)
  const [failure, setFailure] = useState(null)
  const [saved, setSaved] = useState(false)
  async function create(input) {
    if (submitting.current || saved) return
    submitting.current = true; setPending(true); setFailure(null)
    try {
      const program = await service.create(input)
      setSaved(true)
      navigate(`${base}/${program.id}`, { replace: true, state: { createdProgramId: program.id } })
    } catch (error) {
      const ambiguous = ['NETWORK_ERROR', 'INVALID_RESPONSE'].includes(error.code) || error.status >= 500
      setFailure({ message: error.message, ambiguous })
    } finally { submitting.current = false; setPending(false) }
  }
  return <div className="stack stack-lg">
    <PageHeader title="Create Training Program" description="Link competency skills and assign Baristas to a focused training program." actions={<BackButton to={base} disabled={pending} />} />
    {saved ? <LoadingSpinner label="Opening saved training program" /> : <>
      {failure && <Alert tone="error" title="Program could not be confirmed"><p>{failure.message}</p>{failure.ambiguous && <p>A program may already have been created. Verify the outcome with your Trainer or Manager or inspect Training Programs before submitting again. This request will not be retried automatically.</p>}{failure.ambiguous && <Button variant="secondary" to={base} target="_blank" rel="noopener noreferrer">Inspect Training Programs in a new tab</Button>}</Alert>}
      <TrainingProgramForm user={user} service={service} groups={dictionary.data ?? []} dictionaryLoading={dictionary.loading} dictionaryError={dictionary.error?.message} onRetryDictionary={dictionary.retry} pending={pending} onSubmit={create} onCancel={() => navigate(base)} />
    </>}
  </div>
}
export default function TrainingProgramCreatePage() {
  const { user } = useAuth()
  if (!user || !['TRAINER', 'MANAGER'].includes(user.activeRoles[0])) return <AccessDenied />
  return <CreateContent user={user} />
}
