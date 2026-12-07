import UserIdentity from '../../components/UserIdentity.jsx'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Alert, Button, Dialog, Input } from '../../components/ui/index.js'

const actions = { DRAFT: [['PUBLISH','Publish Program']], ACTIVE: [['COMPLETE','Complete Program'],['CANCEL','Cancel Program']], COMPLETED: [['ARCHIVE','Archive Program']], CANCELLED: [['ARCHIVE','Archive Program']], ARCHIVED: [] }
export default function ProgramActions({ service, program, base, onUpdated }) {
  const navigate = useNavigate()
  const [action, setAction] = useState(null), [pending, setPending] = useState(false), [error, setError] = useState(null)
  const [name, setName] = useState(''), [target, setTarget] = useState('')
  const title = action === 'DUPLICATE' ? 'Duplicate Training Program' : action === 'DEADLINE' ? 'Extend Deadline' : (actions[program.status] ?? []).find(([key]) => key === action)?.[1] ?? 'Program action'
  function open(value) { setAction(value); setError(null); setName(`${program.name} – Copy`.slice(0,200)); setTarget(program.targetDate ?? '') }
  async function submit() {
    if (pending) return
    setPending(true); setError(null)
    try {
      const input = { version: program.version }
      const result = action === 'DUPLICATE' ? await service.duplicate(program.id, { ...input, name }) : action === 'DEADLINE' ? await service.extendDeadline(program.id, { ...input, targetDate: target }) : await service.transition(program.id, { ...input, action })
      setAction(null)
      if (action === 'DUPLICATE') navigate(`${base}/${result.id}/edit`)
      else onUpdated(result)
    } catch (failure) { setError(failure) } finally { setPending(false) }
  }
  return <>
    <div className="row training-actions"><Button variant="secondary" onClick={() => open('DUPLICATE')}>Duplicate</Button>{program.status === 'ACTIVE' && <Button variant="secondary" onClick={() => open('DEADLINE')}>Extend Deadline</Button>}{(actions[program.status] ?? []).map(([key,label]) => <Button key={key} variant={key === 'CANCEL' ? 'danger' : 'secondary'} onClick={() => open(key)}>{label}</Button>)}</div>
    <Dialog open={Boolean(action)} title={title} onClose={() => { if (!pending) setAction(null) }} footer={<><Button variant="secondary" disabled={pending} onClick={() => setAction(null)}>Keep current program</Button><Button loading={pending} onClick={submit} disabled={action === 'DUPLICATE' && !name.trim() || action === 'DEADLINE' && (!target || target <= program.targetDate)}>{action === 'DUPLICATE' ? 'Duplicate as Draft' : 'Confirm'}</Button></>}>
      <div className="stack">
        {action === 'DUPLICATE' ? <><p>Copy the description, eligible linked competencies and theoretical materials into a new Draft. No Baristas, dates, evidence, assessments, progress, certificates or notices are copied.</p><p>{program.competencyCount} linked competencies · Responsible Trainer: <UserIdentity user={program.assignedTrainer} compact /></p><Input label="New program name" required maxLength={200} value={name} onChange={event => setName(event.target.value)} /></> : action === 'DEADLINE' ? <><p>Current target: {program.targetDate}. Assigned Baristas will receive a deadline update notice.</p><Input label="New Target Completion Date" required type="date" min={program.targetDate} value={target} onChange={event => setTarget(event.target.value)} /></> : action === 'PUBLISH' ? <p>Publish this Draft to its assigned Baristas? Required information, competencies and assignment eligibility will be checked again. Each Barista receives one publication notice.</p> : <p>{action === 'ARCHIVE' ? 'Archive this program while preserving its training history?' : 'Close this program to all new submissions? Valid evidence already submitted remains assessable by the authorized Trainer. History is preserved; no certificate is issued automatically.'}</p>}
        {error && <Alert tone="error"><p>{error.message}</p>{(error.status >= 500 || ['NETWORK_ERROR','INVALID_RESPONSE'].includes(error.code)) && <p>The change may already have been saved. Review the latest program before submitting again.</p>}<Button variant="secondary" onClick={() => { setAction(null); onUpdated() }}>Reload Program</Button></Alert>}
      </div>
    </Dialog>
  </>
}
