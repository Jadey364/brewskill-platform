import { DateTime, Alert, Badge, Button, Card, Dialog, EmptyState, Input, PageHeader, Select, Table, Tabs, Textarea } from '../../components/ui/index.js'
import { useMemo, useRef, useState } from 'react'
import { useSearchParams } from 'react-router-dom'

import { useAuth } from '../auth/useAuth.js'
import { createPracticeService } from './service.js'
import EvidenceMedia from './EvidenceMedia.jsx'
import { programId as parseId } from '../training/service.js'
import { useTrainingRead, useTrainingService } from '../training/useTrainingRead.js'
import { Pagination, ReadState } from '../training/TrainingReadComponents.jsx'
import '../training/training.css'

const MAX_BYTES = 50 * 1024 * 1024
const ALLOWED = ['image/jpeg', 'video/mp4']
const boundProgram = draft => draft?.participation?.programId

function ProgramContext({ training, id, children }) {
  const read = useTrainingRead(training, 'myDetails', [id])
  return <ReadState read={read} label="Loading assigned training context">{read.data && (read.data.canSubmitEvidence ? children(read.data) : <EmptyState title="This program is unavailable for new evidence" description="New submissions require an active program, current assignment and eligible competencies. Existing drafts, evidence and assessments are preserved." />)}</ReadState>
}

function SubmissionForm({ training, service, initialProgram, initialSkill, draft, mode, pending, onWrite, onCancel }) {
  const [selection, setSelection] = useState(String(boundProgram(draft) ?? initialProgram ?? ''))
  const [skill, setSkill] = useState(String(draft?.skillId ?? initialSkill ?? ''))
  const [notes, setNotes] = useState(draft?.notes ?? '')
  const [search, setSearch] = useState(''), [page, setPage] = useState(0)
  const [validation, setValidation] = useState('')
  const fileRef = useRef(null)
  const editing = mode === 'edit', submittingDraft = mode === 'submit'
  const read = useTrainingRead(training, 'myPrograms', [{ page, size: 25, search, status: 'ACTIVE' }])
  const eligible = read.data?.items.filter(item => item.canSubmitEvidence) ?? []
  async function save(asDraft, program) {
    const file = fileRef.current?.files?.[0] ?? null
    if (pending) return
    if (!editing && (!program?.canSubmitEvidence || !program.skills.some(item => item.available && String(item.skillId) === skill))) { setValidation('Select an available competency linked to this program.'); return }
    if (!editing && !submittingDraft && !file) { setValidation('Please select a file to upload.'); return }
    if (file && (!ALLOWED.includes(file.type) || file.size > MAX_BYTES)) { setValidation('Invalid file type or file size exceeds the allowed limit.'); return }
    setValidation('')
    await onWrite(async () => {
      if (editing) return service.updateDraft(draft.id, notes, file)
      if (submittingDraft) return service.submitDraft(draft.id, parseId(program.id))
      const result = await (asDraft ? service.saveDraft : service.submitEvidence)(parseId(program.id), parseId(skill), notes, file)
      if (fileRef.current) fileRef.current.value = ''
      setNotes('')
      return result
    }, editing ? 'Draft updated.' : asDraft ? 'Draft saved. Submit it when you are ready.' : 'Evidence submitted successfully. Waiting for Trainer assessment.')
  }
  function fields(program) {
    const skills = program?.skills.filter(item => item.available) ?? []
    return <form className="stack" onSubmit={event => { event.preventDefault(); save(false, program) }}><fieldset className="training-form-fields stack" disabled={pending}>
      {draft && <Alert tone="info">{editing ? 'Editing your saved draft. A new file replaces the old one.' : 'Submitting this saved draft requires a current active training assignment.'}</Alert>}
      {draft ? <Input label="Competency Skill" readOnly value={draft.skillName} /> : <Select label="Competency Skill" required value={skill} onChange={event => setSkill(event.target.value)}><option value="">Select a skill...</option>{skills.map(item => <option key={item.skillId} value={item.skillId}>{item.name}</option>)}</Select>}
      {!editing && skill && !skills.some(item => String(item.skillId) === skill) && <Alert tone="warning">The requested skill is no longer available in this program. Select a current required skill.</Alert>}
      {submittingDraft ? <EvidenceMedia evidence={draft} /> : <Input ref={fileRef} label="Image or video evidence" type="file" accept="image/jpeg,video/mp4" required={!editing} hint="JPG image or MP4 video, up to 50 MB." />}
      <Textarea label="Notes" maxLength={2000} readOnly={submittingDraft} value={notes} onChange={event => setNotes(event.target.value)} />
      <div className="row training-material-actions"><Button type="submit" loading={pending}>{editing ? 'Save Changes' : submittingDraft ? 'Submit Draft' : 'Submit Evidence'}</Button>{!draft && <Button variant="secondary" disabled={pending} onClick={() => save(true, program)}>Save Draft</Button>}{draft && <Button variant="secondary" disabled={pending} onClick={onCancel}>Cancel Edit</Button>}</div>
    </fieldset></form>
  }
  return <div className="stack">
    {!editing && <Card title="Your Active Training Programs"><div className="stack"><Input label="Search active programs" type="search" maxLength={254} value={search} onChange={event => { setSearch(event.target.value); setPage(0) }} /><ReadState read={read} label="Loading active program assignments">{read.data && <>
      {eligible.length === 0 && <EmptyState title={page > 0 || search ? 'No eligible programs on this page' : 'No active training programs available'} description="Your Trainer or Manager must assign and publish an eligible program before new evidence can be submitted." />}
      <Select label="Training Program" disabled={Boolean(boundProgram(draft))} value={selection} onChange={event => setSelection(event.target.value)}><option value="">Select an assigned active program</option>{selection && !eligible.some(item => String(item.id) === selection) && <option value={selection}>Selected program from Training</option>}{eligible.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</Select><Pagination data={read.data} page={page} onPage={setPage} label="active programs" />
    </>}</ReadState></div></Card>}
    {validation && <Alert tone="error">{validation}</Alert>}
    {editing ? <Card title="Edit Draft">{fields(null)}</Card> : selection && <ProgramContext training={training} id={selection}>{program => <Card title={submittingDraft ? 'Submit Saved Draft' : program.name} description="Face-to-face coaching. Evidence is bound to your current training assignment.">{fields(program)}</Card>}</ProgramContext>}
  </div>
}

function PracticeRecords({ service, kind, pending, onEdit, onSubmit, onDelete, onView }) {
  const read = useTrainingRead(service, kind === 'drafts' ? 'listDrafts' : 'listHistory', [])
  const columns = [
    { key: 'skill', layout: 'text', header: 'Skill', rowHeader: true, render: item => <>{item.skillName}{boundProgram(item) && <p><Button variant="ghost" to={`/workspace/barista/training/assigned-programs/${boundProgram(item)}`}>View Training Program</Button></p>}</> },
    { key: 'file', layout: 'nowrap', header: 'File', render: item => item.mediaType === 'video/mp4' ? 'MP4 video' : item.mediaType === 'image/jpeg' ? 'JPG image' : 'External link' },
    { key: 'date', layout: 'timestamp', header: kind === 'drafts' ? 'Updated' : 'Submitted', render: item => <DateTime value={kind === 'drafts' ? item.updatedDate : item.submissionDate} withTime /> },
    { key: 'status', layout: 'nowrap', header: 'Status', render: item => <Badge tone={item.status === 'ASSESSED' ? 'success' : 'warning'}>{item.status}</Badge> },
    { key: 'actions', layout: 'actions', header: 'Actions', render: item => <div className="row training-material-actions"><Button variant="secondary" onClick={() => onView(item)}>View</Button>{kind === 'drafts' && <><Button disabled={pending} onClick={() => onSubmit(item)}>Submit</Button><Button variant="secondary" disabled={pending} onClick={() => onEdit(item)}>Edit</Button><Button variant="danger" disabled={pending} onClick={() => onDelete(item)}>Delete</Button></>}</div> },
  ]
  return <Card title={kind === 'drafts' ? 'Saved Drafts' : 'Submission History'}><ReadState read={read} label={kind === 'drafts' ? 'Loading drafts' : 'Loading submission history'}>{read.data && (read.data.length === 0 ? <EmptyState title={kind === 'drafts' ? 'No drafts' : 'No submissions yet'} description={kind === 'drafts' ? 'Save a submission as a draft to continue later.' : 'Submitted evidence appears here.'} /> : <Table caption={kind === 'drafts' ? 'Saved practice drafts' : 'Practice submission history'} columns={columns} rows={read.data} />)}</ReadState></Card>
}

function PracticeWorkspace({ initialProgram, initialSkill, routeError }) {
  const { request } = useAuth(), training = useTrainingService()
  const service = useMemo(() => createPracticeService(request), [request])
  const [tab, setTab] = useState('new'), [draft, setDraft] = useState(null), [mode, setMode] = useState('new')
  const [notice, setNotice] = useState(''), [failure, setFailure] = useState(null), [pending, setPending] = useState(false)
  const [revision, setRevision] = useState(0), [deleteTarget, setDeleteTarget] = useState(null), [viewTarget, setViewTarget] = useState(null)
  const cancelDeleteRef = useRef(null)
  async function write(action, message) {
    if (pending) return false
    setPending(true); setFailure(null); setNotice('')
    try { await action(); setNotice(message); setRevision(value => value + 1); setDraft(null); setMode('new'); return true } catch (error) { setFailure(error); return false } finally { setPending(false) }
  }
  function open(item, action) { setDraft(item); setMode(action); setTab('new'); setFailure(null); setNotice('') }
  return <div className="stack stack-lg"><PageHeader title="Submit Practice Evidence" description="Upload JPG or MP4 evidence from face-to-face coaching in an active program assigned to you." />
    {notice && <Alert tone="success" onDismiss={() => setNotice('')}>{notice}</Alert>}
    {(failure || routeError) && <Alert tone="error">{failure?.message ?? routeError}{failure && (failure.status >= 500 || ['NETWORK_ERROR', 'INVALID_RESPONSE'].includes(failure.code)) && <p>The operation may already have been saved. Review the outcome before trying again. It will not be retried automatically.</p>}</Alert>}
    <Tabs label="Practice evidence" value={tab} onValueChange={setTab} items={[
      { value: 'new', label: mode === 'edit' ? 'Edit Draft' : mode === 'submit' ? 'Submit Draft' : 'New Submission', content: !routeError && <SubmissionForm key={`${draft?.id ?? 'new'}-${mode}`} training={training} service={service} initialProgram={initialProgram} initialSkill={initialSkill} draft={draft} mode={mode} pending={pending} onWrite={write} onCancel={() => { setDraft(null); setMode('new') }} /> },
      { value: 'drafts', label: 'Drafts', content: tab === 'drafts' && <PracticeRecords key={`drafts-${revision}`} service={service} kind="drafts" pending={pending} onEdit={item => open(item, 'edit')} onSubmit={item => open(item, 'submit')} onDelete={setDeleteTarget} onView={setViewTarget} /> },
      { value: 'history', label: 'History', content: tab === 'history' && <PracticeRecords key={`history-${revision}`} service={service} kind="history" pending={pending} onView={setViewTarget} /> },
    ]} />
    <Dialog open={Boolean(deleteTarget)} onClose={() => { if (!pending) setDeleteTarget(null) }} title="Delete Draft?" initialFocusRef={cancelDeleteRef} description="The draft and its uploaded file will be permanently removed." footer={<><Button ref={cancelDeleteRef} variant="secondary" disabled={pending} onClick={() => setDeleteTarget(null)}>Cancel</Button><Button variant="danger" loading={pending} onClick={async () => { if (await write(() => service.deleteDraft(deleteTarget.id), 'Draft deleted.')) setDeleteTarget(null) }}>Delete Draft</Button></>} />
    <Dialog open={Boolean(viewTarget)} onClose={() => setViewTarget(null)} title={viewTarget ? `Evidence — ${viewTarget.skillName}` : 'Evidence'}>{viewTarget && <EvidenceMedia evidence={viewTarget} />}</Dialog>
  </div>
}

export default function PracticePage() {
  const [query] = useSearchParams()
  let initialProgram = '', initialSkill = '', routeError = ''
  try { if (query.has('programId')) initialProgram = String(parseId(query.get('programId'))); if (query.has('skillId')) initialSkill = String(parseId(query.get('skillId'))) } catch { routeError = 'The requested program or skill identifier is invalid.' }
  return <PracticeWorkspace key={query.toString()} initialProgram={initialProgram} initialSkill={initialSkill} routeError={routeError} />
}
