import { useState } from 'react'
import { Button, Card, DateTime, EmptyState, Input, Select, Textarea } from '../../components/ui/index.js'
import { useAuth } from '../auth/useAuth.js'
import { useTrainingRead } from './useTrainingRead.js'
import { ReadState } from './TrainingReadComponents.jsx'
import { LearningAudit, LearningError, LearningStatus } from './LearningShared.jsx'
import { libraryPath } from './learningFormat.js'
import { useLearningAction, useLearningService } from './learningService.js'

function UsageCard({ row, program, role, service, onChange }) {
  const action = useLearningAction()
  const [comments, setComments] = useState('')
  const editable = ['ACTIVE', 'DRAFT'].includes(program.status)
  const manager = role === 'MANAGER'
  const review = editable && manager && row.status === 'PENDING'
  function decide(decision) {
    action.run(() => service.decide(program.id, row.id, { version: row.revision, action: decision, comments }), onChange)
  }
  return <Card title={row.resourceName} description={`Version ${row.resourceVersion}`}>
    <div className="stack">
      <div className="row"><LearningStatus value={row.status} />
        {row.publishedAt && <span>Published <DateTime value={row.publishedAt} /></span>}
        <Button variant="ghost" to={`${libraryPath(role)}/${row.resourceId}?version=${row.resourceVersion}`}>Preview resource</Button>
      </div>
      <LearningAudit entries={row.reviews} />
      {review && <>
        <Textarea label="Usage review comments" value={comments} onChange={event => setComments(event.target.value)}
          maxLength={2000} hint="A reason is required when rejecting usage." />
        <div className="row">
          <Button disabled={action.busy} onClick={() => decide('APPROVE')}>Approve usage</Button>
          <Button variant="danger" disabled={action.busy || !comments.trim()} onClick={() => decide('REJECT')}>Reject usage</Button>
        </div>
      </>}
      {editable && row.status === 'REJECTED' && <div><Button variant="secondary" disabled={action.busy}
        onClick={() => decide('RESUBMIT')}>Resubmit usage</Button></div>}
      {manager && program.status === 'ACTIVE' && row.status === 'APPROVED' && <div>
        <Button disabled={action.busy} onClick={() => decide('PUBLISH')}>Publish to enrolled Baristas</Button>
      </div>}
      <LearningError error={action.error} />
    </div>
  </Card>
}

function AttachmentVersions({ item, program, service, onAttached }) {
  const read = useTrainingRead(service, 'details', [item.id, item.latestApprovedVersion])
  const action = useLearningAction()
  const [selected, setSelected] = useState(item.latestApprovedVersion)
  return <ReadState read={read} label="Loading approved versions">
    <Select label="Approved version to attach" value={selected} onChange={event => setSelected(Number(event.target.value))}>
      {(read.data?.versions ?? []).filter(version => ['APPROVED', 'PUBLISHED'].includes(version.status)).map(version =>
        <option key={version.version} value={version.version}>Version {version.version} · {version.metadata.name}</option>)}
    </Select>
    <div><Button disabled={!read.data || action.busy} onClick={() =>
      action.run(() => service.attach(program.id, { id: item.id, latestApprovedVersion: selected }), onAttached)}>Attach for Manager approval</Button></div>
    <LearningError error={action.error} />
  </ReadState>
}

function AttachResource({ program, service, onAttached }) {
  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)
  const [id, setId] = useState('')
  const read = useTrainingRead(service, 'library', [{ search, reusable: true, page }])
  const item = read.data?.find(resource => String(resource.id) === id)
  return <Card title="Attach an approved resource"><div className="stack">
    <Input label="Search approved resources" maxLength={254} value={search}
      onChange={event => { setSearch(event.target.value); setId(''); setPage(0) }} />
    <ReadState read={read} label="Loading approved resources">
      <Select label="Approved resource" value={id} onChange={event => setId(event.target.value)}>
        <option value="">Select a resource</option>
        {(read.data ?? []).map(resource => <option key={resource.id} value={resource.id}>{resource.metadata.name}</option>)}
      </Select>
      <div className="row">
        <Button variant="secondary" disabled={!page} onClick={() => { setId(''); setPage(value => value - 1) }}>Previous resources</Button>
        <Button variant="secondary" disabled={(read.data?.length ?? 0) < 30} onClick={() => { setId(''); setPage(value => value + 1) }}>Next resources</Button>
      </div>
      {item && <AttachmentVersions key={item.id} item={item} program={program} service={service} onAttached={() => { setId(''); onAttached() }} />}
    </ReadState>
  </div></Card>
}

export function ProgramLearningPanel({ program }) {
  const { user } = useAuth()
  const service = useLearningService()
  const read = useTrainingRead(service, 'usages', [program.id])
  const role = user.activeRoles[0]
  return <div className="stack">
    {['ACTIVE', 'DRAFT'].includes(program.status) && <AttachResource program={program} service={service} onAttached={read.retry} />}
    <ReadState read={read} label="Loading program resource usage">
      {read.data?.length ? read.data.map(row => <UsageCard key={row.id} row={row} program={program}
        role={role} service={service} onChange={read.retry} />)
        : <EmptyState title="No learning resources attached" description="Choose an approved resource to request program usage." />}
    </ReadState>
  </div>
}

export function AssignedLearningPanel({ programId }) {
  const service = useLearningService()
  const read = useTrainingRead(service, 'assigned', [programId])
  return <ReadState read={read} label="Loading published learning resources">
    <div className="stack">{read.data?.length ? read.data.map(item => <Card key={item.id} title={item.name}
      description={item.description} actions={<Button to={`/workspace/barista/training/assigned-programs/${programId}/learning/${item.id}`}>Open learning resource</Button>}>
      <span>{item.category}</span>
    </Card>) : <EmptyState title="No published resources" description="Published learning resources for this program will appear here." />}</div>
  </ReadState>
}
