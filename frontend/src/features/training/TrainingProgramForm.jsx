import { useId, useState } from 'react'
import { Button, Card, Input, Textarea } from '../../components/ui/index.js'
import BaristaAssignmentDialog from './BaristaAssignmentDialog.jsx'
import CompetencySelector from './CompetencySelector.jsx'
import TrainerSelector from './TrainerSelector.jsx'
import { safeId } from './service.js'

export default function TrainingProgramForm({ user, service, groups, dictionaryLoading, dictionaryError, onRetryDictionary, pending, onSubmit, onCancel, initialValues = {}, initialProgram = null, submitLabel = 'Create Program' }) {
  const manager = user.activeRoles[0] === 'MANAGER'
  const [values, setValues] = useState(() => ({ name: '', description: '', targetDate: '', skillIds: [], baristas: [], trainer: null, ...initialValues }))
  const [errors, setErrors] = useState({})
  const [assigning, setAssigning] = useState(false)
  const baristaErrorId = useId()
  const protectedSkills = initialProgram?.skills.filter(skill => skill.referenced).map(skill => skill.skillId) ?? []
  const protectedBaristas = initialProgram?.baristas.filter(item => item.referenced).map(item => item.userId) ?? []
  const trainerReadOnly = manager && initialProgram && !initialProgram.canReassignTrainer
  function change(field, value) { setValues(previous => ({ ...previous, [field]: value })); setErrors(previous => ({ ...previous, [field]: null })) }
  const trainer = manager ? values.trainer : { id: user.userId, fullName: user.fullName }
  function submit(event) {
    event.preventDefault()
    if (pending) return
    const next = {}
    if (!values.name.trim()) next.name = 'Program Name is required.'
    else if (values.name.trim().length > 200) next.name = 'Program Name must not exceed 200 characters.'
    if (values.description.length > 2000) next.description = 'Description must not exceed 2000 characters.'
    if (!values.targetDate) next.targetDate = 'Target Date is required.'
    if (!values.skillIds.length) next.skillIds = 'A training program must have at least one competency linked.'
    else if (values.skillIds.length > 1000) next.skillIds = 'Select at most 1000 competencies.'
    if (!values.baristas.length) next.baristas = 'Please assign at least one Barista.'
    else if (values.baristas.length > 1000) next.baristas = 'Select at most 1000 Baristas.'
    if (!trainer) next.trainer = 'Please select a responsible Trainer.'
    const available = new Set(groups.flatMap(group => group.skills.map(skill => skill.id)))
    if (values.skillIds.some(id => !available.has(id))) next.skillIds = 'Some selected competencies are no longer available.'
    try { if (trainer) safeId(trainer.id); values.skillIds.forEach(safeId); values.baristas.forEach(item => safeId(item.id)) } catch (error) { next.identifiers = error.message }
    setErrors(next)
    if (Object.keys(next).length || dictionaryLoading || dictionaryError) return
    onSubmit({ name: values.name.trim(), description: values.description, targetDate: values.targetDate, assignedTrainerId: trainer.id, skillIds: values.skillIds, baristaIds: values.baristas.map(item => item.id) })
  }
  return <form onSubmit={submit} noValidate aria-label="Training program form">
    <fieldset disabled={pending} className="training-form-fields" aria-label="Training program fields">
      <div className="training-form-layout">
        <div className="stack stack-lg">
          <Card title="Program Information"><div className="stack">
            <Input label="Program Name" required maxLength={200} value={values.name} error={errors.name} onChange={event => change('name', event.target.value)} />
            <Textarea label="Description" maxLength={2000} value={values.description} error={errors.description} onChange={event => change('description', event.target.value)} />
            <Input label="Target Completion Date" required type="date" value={values.targetDate} error={errors.targetDate} onChange={event => change('targetDate', event.target.value)} />
            {trainerReadOnly ? <Input label="Responsible Trainer" required readOnly value={values.trainer.fullName} hint="Historical training references prevent Trainer reassignment." /> : manager ? <TrainerSelector service={service} selected={values.trainer} error={errors.trainer} onChange={value => change('trainer', value)} /> : <Input label="Responsible Trainer" required readOnly value={user.fullName || user.username} hint="You are responsible for this program." />}
          </div></Card>
          <Card title="Linked Competencies"><CompetencySelector groups={groups} selected={values.skillIds} onChange={value => change('skillIds', value)} loading={dictionaryLoading} error={dictionaryError} onRetry={onRetryDictionary} validationError={errors.skillIds} protectedIds={protectedSkills} /></Card>
          <Card title="Assigned Baristas"><div className="stack">
            <div className="row"><span>{values.baristas.length} Baristas assigned</span><Button variant="secondary" aria-haspopup="dialog" aria-describedby={errors.baristas ? baristaErrorId : undefined} onClick={() => setAssigning(true)}>Assign Baristas</Button></div>
            {values.baristas.map(item => <div className="training-assignee" key={item.id}><span><strong>{item.fullName}</strong><span className="text-small text-muted">{item.email || 'Email not provided'}</span>{item.available === false && <span className="text-small text-muted">Unavailable account · retained assignment</span>}{protectedBaristas.includes(item.id) && <span className="text-small text-muted">Required by historical training references.</span>}</span><Button disabled={protectedBaristas.includes(item.id)} variant="ghost" aria-label={`Remove ${item.fullName}`} onClick={() => change('baristas', values.baristas.filter(value => value.id !== item.id))}>Remove</Button></div>)}
            {errors.baristas && <p id={baristaErrorId} className="field-error" role="alert">{errors.baristas}</p>}
          </div></Card>
        </div>
        <aside className="training-summary"><Card title="Program Summary"><dl className="training-summary-list">
          <div><dt>Required competencies</dt><dd>{values.skillIds.length}</dd></div><div><dt>Assigned Baristas</dt><dd>{values.baristas.length}</dd></div><div><dt>Responsible Trainer</dt><dd>{trainer?.fullName || 'Not selected'}</dd></div><div><dt>Target completion date</dt><dd>{values.targetDate || 'Not selected'}</dd></div>
        </dl><div className="stack">{errors.identifiers && <p role="alert" className="field-error">{errors.identifiers}</p>}<Button type="submit" loading={pending} disabled={dictionaryLoading || Boolean(dictionaryError)}>{submitLabel}</Button><Button variant="secondary" onClick={onCancel}>Cancel</Button></div></Card></aside>
      </div>
    </fieldset>
    {assigning && <BaristaAssignmentDialog service={service} selected={values.baristas} protectedIds={protectedBaristas} editing={Boolean(initialProgram)} onCancel={() => setAssigning(false)} onConfirm={items => { change('baristas', items); setAssigning(false) }} />}
  </form>
}
