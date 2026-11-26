import { useRef, useState } from 'react'
import { Alert, Button, Dialog, Input, Select, Textarea } from '../../components/ui/index.js'

const newCriterion = () => ({ key: crypto.randomUUID(), name: '', description: '' })
export default function SkillDialog({ skill, groupName, onClose, onSave }) {
  const [name, setName] = useState(skill?.name ?? '')
  const [scoringScale, setScoringScale] = useState(skill?.scoringScale ?? 'ONE_TO_FIVE')
  const [criteria, setCriteria] = useState(() => skill ? skill.criteria.map(c => ({ ...c, key: String(c.id) })) : [newCriterion()])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [invalid, setInvalid] = useState(false)
  const pending = useRef(false)
  const firstInput = useRef(null)
  function updateCriterion(key, field, value) { setCriteria(current => current.map(c => c.key === key ? { ...c, [field]: value } : c)) }
  async function submit(event) {
    event.preventDefault()
    if (pending.current) return
    if (!name.trim() || criteria.length === 0 || criteria.some(c => !c.name.trim())) {
      setInvalid(true); setError('Please fill out all required fields.'); firstInput.current?.focus(); return
    }
    pending.current = true; setBusy(true); setError(''); setInvalid(false)
    try {
      await onSave({ name: name.trim(), scoringScale, criteria: criteria.map(c => ({ ...(c.id ? { id: c.id } : {}), name: c.name.trim(), description: c.description.trim() })), ...(skill ? { version: skill.version } : {}) })
    } catch (failure) { setError(failure.message || 'The skill could not be saved.') }
    finally { pending.current = false; setBusy(false) }
  }
  return <Dialog open title={skill ? 'Edit Skill' : 'Add Skill'} description={groupName} onClose={() => { if (!pending.current) onClose() }} initialFocusRef={firstInput}>
    <form className="stack" onSubmit={submit} noValidate aria-busy={busy}>
      {error && <Alert tone="error">{error}</Alert>}
      <Input ref={firstInput} label="Skill Name" required maxLength={200} value={name} error={invalid && !name.trim() ? 'Skill Name is required.' : ''} onChange={event => setName(event.target.value)} disabled={busy} />
      <Select label="Scoring Scale" required value={scoringScale} onChange={event => setScoringScale(event.target.value)} disabled={busy}><option value="ONE_TO_FIVE">1–5</option><option value="ZERO_TO_HUNDRED">0–100</option></Select>
      <fieldset className="competency-criteria-fields" disabled={busy}>
        <legend className="text-card">Assessment Criteria</legend>
        {criteria.map((criterion, index) => <div className="stack competency-criterion-field" key={criterion.key}>
          <Input label={`Criterion ${index + 1} Name`} required maxLength={200} value={criterion.name} error={invalid && !criterion.name.trim() ? 'Criterion Name is required.' : ''} onChange={event => updateCriterion(criterion.key, 'name', event.target.value)} />
          <Textarea label={`Criterion ${index + 1} Description`} maxLength={2000} rows={2} value={criterion.description} onChange={event => updateCriterion(criterion.key, 'description', event.target.value)} />
          <Button variant="ghost" aria-label={`Remove Criterion ${index + 1}`} disabled={criteria.length === 1} onClick={() => setCriteria(current => current.filter(c => c.key !== criterion.key))}>Remove Criterion</Button>
        </div>)}
        <Button variant="secondary" disabled={criteria.length >= 100} onClick={() => setCriteria(current => [...current, newCriterion()])}>+ Add Criterion</Button>
      </fieldset>
      <div className="row competency-form-actions"><Button variant="secondary" onClick={onClose} disabled={busy}>Cancel</Button><Button type="submit" loading={busy}>Save</Button></div>
    </form>
  </Dialog>
}

