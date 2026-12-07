import UserIdentity from '../../components/UserIdentity.jsx'
import { userIdentityLabel } from '../../components/userIdentityLabel.js'
import { useId, useState } from 'react'
import { Alert, Button, Card, Dialog, Input, Textarea } from '../../components/ui/index.js'
import BaristaAssignmentDialog from './BaristaAssignmentDialog.jsx'
import CompetencySelector from './CompetencySelector.jsx'
import TrainerSelector from './TrainerSelector.jsx'
import TrainingMaterialsPanel from './TrainingMaterialsPanel.jsx'
import { safeId } from './service.js'

export default function TrainingProgramForm({ user, service, groups, dictionaryLoading, dictionaryError, onRetryDictionary, pending, onSubmit, onCancel, initialValues = {}, initialProgram = null, submitLabel = 'Publish Program' }) {
  const manager = user.activeRoles[0] === 'MANAGER'
  const [values, setValues] = useState(() => ({ name: '', description: '', targetDate: '', startDate: '', skillIds: [], baristas: [], trainer: null, ...initialValues }))
  const [errors, setErrors] = useState({})
  const [assigning, setAssigning] = useState(false)
  const [review, setReview] = useState(null), [managingMaterials, setManagingMaterials] = useState(false)
  const [materialVersion, setMaterialVersion] = useState(initialProgram?.version)
  const added = values.baristas.filter(item => !initialProgram?.baristas.some(original => original.userId === item.id))
  const removed = initialProgram?.baristas.filter(item => !values.baristas.some(current => current.id === item.userId)) ?? []
  const baristaErrorId = useId()
  const protectedSkills = initialProgram?.skills.filter(skill => skill.referenced).map(skill => skill.skillId) ?? []
  const protectedBaristas = initialProgram?.baristas.filter(item => item.referenced).map(item => item.userId) ?? []
  const trainerReadOnly = manager && initialProgram && !initialProgram.canReassignTrainer
  function change(field, value) { setValues(previous => ({ ...previous, [field]: value })); setErrors(previous => ({ ...previous, [field]: null })) }
  const trainer = manager ? values.trainer : { id: user.userId, fullName: user.fullName, username: user.username, avatarUrl: user.avatarUrl }
  function submit(event) {
    event.preventDefault()
    if (pending) return
    const draft = initialProgram?.status === 'DRAFT' || event.nativeEvent.submitter?.value === 'DRAFT'
    const next = {}
    if (!values.name.trim()) next.name = 'Program Name is required.'
    else if (values.name.trim().length > 200) next.name = 'Program Name must not exceed 200 characters.'
    if (values.description.length > 2000) next.description = 'Description must not exceed 2000 characters.'
    if (!initialProgram && !draft && !values.startDate) next.startDate = 'Start Date is required to publish.'
    if (!draft && !values.targetDate) next.targetDate = 'Target Date is required.'
    if (!draft && !values.skillIds.length) next.skillIds = 'A training program must have at least one competency linked.'
    else if (values.skillIds.length > 1000) next.skillIds = 'Select at most 1000 competencies.'
    if (!draft && !values.baristas.length) next.baristas = 'Please assign at least one Barista.'
    else if (values.baristas.length > 1000) next.baristas = 'Select at most 1000 Baristas.'
    if (!trainer) next.trainer = 'Please select a responsible Trainer.'
    const available = new Set(groups.flatMap(group => group.skills.map(skill => skill.id)))
    if (values.skillIds.some(id => !available.has(id))) next.skillIds = 'Some selected competencies are no longer available.'
    try { if (trainer) safeId(trainer.id); values.skillIds.forEach(safeId); values.baristas.forEach(item => safeId(item.id)) } catch (error) { next.identifiers = error.message }
    if (values.startDate && values.targetDate && values.targetDate < values.startDate) next.targetDate = 'Target Completion Date must be on or after Start Date.'
    setErrors(next)
    if (Object.keys(next).length || dictionaryLoading || dictionaryError) return
    const input = { name: values.name.trim(), description: values.description, targetDate: values.targetDate || null, assignedTrainerId: trainer.id, skillIds: values.skillIds, baristaIds: values.baristas.map(item => item.id), ...(values.startDate ? { startDate: values.startDate } : {}), ...(draft ? { draft: true } : {}), ...(initialProgram ? { version: materialVersion } : {}) }
    if (!initialProgram && !draft || initialProgram && (added.length > 0 || removed.length > 0)) setReview(input)
    else onSubmit(input)
  }
  return <><form onSubmit={submit} noValidate aria-label="Training program form">
    <fieldset disabled={pending} className="training-form-fields" aria-label="Training program fields">
      <div className="training-form-layout">
        <div className="stack stack-lg">
          <Card title="Program Information"><div className="stack">
            <Input label="Program Name" required maxLength={200} value={values.name} error={errors.name} onChange={event => change('name', event.target.value)} />
            <Textarea label="Description" maxLength={2000} value={values.description} error={errors.description} onChange={event => change('description', event.target.value)} />
            <Input label="Start Date" type="date" error={errors.startDate} value={values.startDate} onChange={event => change('startDate', event.target.value)} />
            <Input label="Target Completion Date" required type="date" value={values.targetDate} error={errors.targetDate} onChange={event => change('targetDate', event.target.value)} />
            {trainerReadOnly ? <Input label="Responsible Trainer" required readOnly value={values.trainer.fullName} hint={<><UserIdentity user={values.trainer} compact /><span>Historical training references prevent Trainer reassignment.</span></>} /> : manager ? <TrainerSelector service={service} selected={values.trainer} error={errors.trainer} onChange={value => change('trainer', value)} /> : <Input label="Responsible Trainer" required readOnly value={user.fullName || user.username} hint={<><UserIdentity user={user} compact /><span>You are responsible for this program.</span></>} />}
          </div></Card>
          <Card title="Linked Competencies"><CompetencySelector groups={groups} selected={values.skillIds} onChange={value => change('skillIds', value)} loading={dictionaryLoading} error={dictionaryError} onRetry={onRetryDictionary} validationError={errors.skillIds} protectedIds={protectedSkills} /></Card>
          <Card title="Training Materials"><p>Theory only; practical coaching takes place face-to-face.</p>{initialProgram ? <><p>Save competency changes before associating materials with newly linked skills.</p><Button variant="secondary" onClick={() => setManagingMaterials(value => !value)}>Manage theory materials</Button></> : <p>Save as Draft to add theoretical notes, reference links and private PDF documents before publishing.</p>}</Card>
          <Card title="Assigned Baristas"><div className="stack">
            {initialProgram && <Alert tone="warning">Removing an existing assignment retires it only after Save Changes and your confirmation. Historical references may prevent removal.</Alert>}
            {initialProgram && <p>{added.length} additions · {removed.length} removals</p>}
            <div className="row"><span>{values.baristas.length} Baristas assigned</span><Button variant="secondary" aria-haspopup="dialog" aria-describedby={errors.baristas ? baristaErrorId : undefined} onClick={() => setAssigning(true)}>Assign Baristas</Button></div>
            {values.baristas.map(item => <div className="training-assignee" key={item.id}><span><UserIdentity user={item} compact />{item.available === false && <span className="text-small text-muted">Unavailable account · retained assignment</span>}{protectedBaristas.includes(item.id) && <span className="text-small text-muted">Required by historical training references.</span>}</span><Button disabled={protectedBaristas.includes(item.id)} variant="ghost" aria-label={`Remove ${userIdentityLabel(item)}`} onClick={() => change('baristas', values.baristas.filter(value => value.id !== item.id))}>Remove</Button></div>)}
            {errors.baristas && <p id={baristaErrorId} className="field-error" role="alert">{errors.baristas}</p>}
          </div></Card>
        </div>
        <aside className="training-summary"><Card title="Program Summary"><dl className="training-summary-list">
          <div><dt>Required competencies</dt><dd>{values.skillIds.length}</dd></div><div><dt>Assigned Baristas</dt><dd>{values.baristas.length}</dd></div><div><dt>Responsible Trainer</dt><dd>{trainer ? <UserIdentity user={trainer} compact /> : 'Not selected'}</dd></div><div><dt>Target completion date</dt><dd>{values.targetDate || 'Not selected'}</dd></div>
        </dl><div className="stack">{errors.identifiers && <p role="alert" className="field-error">{errors.identifiers}</p>}{!initialProgram && <Button type="submit" value="DRAFT" variant="secondary" loading={pending} disabled={dictionaryLoading || Boolean(dictionaryError)}>Save as Draft</Button>}<Button type="submit" loading={pending} disabled={dictionaryLoading || Boolean(dictionaryError)}>{submitLabel}</Button><Button variant="secondary" onClick={onCancel}>Cancel</Button></div></Card></aside>
      </div>
    </fieldset>
    <Dialog open={Boolean(review)} title={initialProgram ? 'Confirm Barista Assignment Changes' : 'Publish Training Program?'} onClose={() => setReview(null)} footer={<><Button variant="secondary" onClick={() => setReview(null)}>Keep editing assignments</Button><Button onClick={() => { const input = review; setReview(null); onSubmit(input) }}>{initialProgram ? 'Confirm Assignment Changes' : 'Confirm Publication'}</Button></>}><div className="stack">{!initialProgram && <p>Publish this program to its assigned Baristas? Eligibility is checked again and each initial enrollment receives one assignment notice.</p>}<p>{added.length} additions · {removed.length} removals</p>{trainer && <UserIdentity user={trainer} compact />}{added.length > 0 && <div className="stack"><p>Added:</p>{added.map(item => <UserIdentity key={item.id} user={item} compact />)}</div>}{removed.length > 0 && <Alert tone="warning"><p>Remove:</p>{removed.map(item => <UserIdentity key={item.userId} user={item} compact />)}<p>Protected historical assignments cannot be removed.</p></Alert>}<p>Changes are saved atomically with the program. The backend rechecks eligibility, scope and the current version.</p></div></Dialog>
    {assigning && <BaristaAssignmentDialog service={service} selected={values.baristas} protectedIds={protectedBaristas} editing={Boolean(initialProgram)} onCancel={() => setAssigning(false)} onConfirm={items => { change('baristas', items); setAssigning(false) }} />}
  </form>
    {managingMaterials && initialProgram && <TrainingMaterialsPanel service={service} program={{ ...initialProgram, version: materialVersion }} editable onVersion={setMaterialVersion} />}
  </>
}
