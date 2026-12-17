import { useEffect, useState } from 'react'
import { useParams, useSearchParams } from 'react-router-dom'
import { Alert, Button, Card, DateTime, PageHeader, Select, Textarea } from '../../components/ui/index.js'
import BackButton from '../../app/components/BackButton.jsx'
import { useAuth } from '../auth/useAuth.js'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { ReadState } from './TrainingReadComponents.jsx'
import LearningResourceEditor from './LearningResourceEditor.jsx'
import { LearningAudit, LearningError, LearningMedia, LearningStatus, SourceReferences } from './LearningShared.jsx'
import { libraryPath, readable } from './learningFormat.js'
import { useLearningAction, useLearningService } from './learningService.js'
import { PracticalGuide } from './PracticalStoryboard.jsx'

function Preview({ content }) {
  return <>
    {content.tutorial && <PracticalGuide tutorial={content.tutorial} staff />}
    <Card title="Theory lessons"><div className="stack">
      {content.lessons.map(({ title, text, sources }, i) => <details key={i}><summary>{title}</summary>
        <p className="learning-prose">{text}</p><SourceReferences sources={sources} />
      </details>)}
    </div></Card>
    <Card title="Video slides"><div className="stack">
      {content.slides.map(slide => slide.title).join(' · ')}
    </div></Card>
    <Card title="Question bank" description={`${content.questions.length} questions · ${content.quizRules.count} per practice attempt`}>
      <div className="stack">{content.questions.map((question, index) => <details key={index}>
        <summary>{question.prompt}</summary><p>{question.topic} · {readable(question.difficulty)}</p>
        <ol>{question.options.map((option, i) => <li key={i}>{i === question.correctOption ? <strong>{option} (correct)</strong> : option}</li>)}</ol>
        <p>{question.explanation}</p><SourceReferences sources={question.sources} />
      </details>)}</div>
    </Card>
  </>
}

const pending = view => ['QUEUED', 'RUNNING'].includes(view?.generation?.status)
const generationTitles = {
  WAITING: 'Queued for generation', READING_PDF: 'Reading source PDF',
  GENERATING_CONTENT: 'Generating source-grounded content',
  VALIDATING_CONTENT: 'Checking content and citations', VALIDATING_QUIZ: 'Checking the question bank',
  RENDERING_VIDEO: 'Rendering video and narration', COMPLETE: 'Generation complete',
  MISSING_MEDIA: 'Practical scenes need attention', PROVIDER_FAILED: 'AI provider unavailable',
  SOURCE_FAILED: 'Source PDF could not be read', VALIDATION_FAILED: 'Generated content could not be validated',
  RENDER_FAILED: 'Video generation failed', CANCELLED: 'Generation cancelled',
}

function ResourceDetails({ id, linkedVersion }) {
  const { user } = useAuth()
  const role = user.activeRoles[0]
  const service = useLearningService()
  const action = useLearningAction()
  const dictionary = useTrainingRead(useTrainingService(), 'dictionary', [])
  const [selection, setSelection] = useState(linkedVersion)
  const read = useTrainingRead(service, 'details', [id, selection])
  const [update, setUpdate] = useState(null)
  const [editing, setEditing] = useState(false)
  const [comments, setComments] = useState('')
  const [pollError, setPollError] = useState(null)
  const view = update ?? read.data
  const running = pending(view)
  const current = view?.version.version
  useEffect(() => {
    if (!running) return
    let live = true
    let timer
    async function poll() {
      try {
        const result = await service.details(id, current)
        if (!live) return
        setPollError(null)
        setUpdate(result)
        if (!pending(result)) return
      } catch (error) {
        if (!live) return
        setPollError(error.message)
      }
      timer = window.setTimeout(poll, 4000)
    }
    timer = window.setTimeout(poll, 4000)
    return () => { live = false; window.clearTimeout(timer) }
  }, [current, id, running, service])

  const latest = view?.resource.canEdit && current === view.resource.latestVersion
  const contentStage = view?.version.status
  const canReview = latest && (role === 'TRAINER' && contentStage === 'TRAINER_REVIEW'
    || role === 'MANAGER' && contentStage === 'MANAGER_APPROVAL')
  function changeVersion(event) {
    const version = Number(event.target.value)
    setSelection(version)
    setUpdate(null)
    setEditing(false)
    setComments('')
    setPollError(null)
  }
  function command(actionName) {
    action.run(() => service.review(id, { version: current, action: actionName, comments }), result => {
      setUpdate(result)
      setComments('')
    })
  }
  const skills = new Map((dictionary.data ?? []).flatMap(group => group.skills.map(skill => [skill.id, skill.name])))
  return <div className="stack stack-lg">
    <div><BackButton to={libraryPath(role)} /></div>
    <PageHeader title={view?.version.metadata.name ?? 'Learning Resource'} description={view?.version.metadata.description} />
    {!view ? <ReadState read={read} label="Loading resource version" /> : <>
      <Card title="Resource version"><div className="stack">
        <div className="row"><LearningStatus value={contentStage} /><span>{view.version.metadata.category}</span>
          <span>Latest visible version {view.resource.latestVersion}</span><span>Latest approved {view.resource.latestApprovedVersion ?? '—'}</span>
        </div>
        <Select label="Version history" value={current} onChange={changeVersion}>
          {view.versions.map(version => <option key={version.version} value={version.version}>Version {version.version} · {readable(version.status)}</option>)}
        </Select>
        <dl className="training-summary-list">
          <div><dt>Competencies</dt><dd>{view.version.metadata.skillIds.map(skill => skills.get(skill) ?? `Skill #${skill}`).join(', ')}</dd></div>
          <div><dt>Creator</dt><dd>User #{view.resource.creatorId}</dd></div>
          <div><dt>Responsible Trainer</dt><dd>User #{view.resource.responsibleTrainerId}</dd></div>
          <div><dt>Created</dt><dd><DateTime value={view.resource.createdAt} /></dd></div>
          <div><dt>Version created</dt><dd><DateTime value={view.version.createdAt} /></dd></div>
          <div><dt>Generated</dt><dd><DateTime value={view.version.generatedAt} empty="Awaiting generation" /></dd></div>
          <div><dt>Last review</dt><dd><DateTime value={view.version.reviewedAt} empty="Awaiting review" /></dd></div>
        </dl>
        {view.generation && <Alert tone={view.generation.stage === 'MISSING_MEDIA' || view.generation.stage === 'CANCELLED'
          ? 'warning' : view.generation.status === 'FAILED' ? 'error' : 'info'}
          title={generationTitles[view.generation.stage] ?? readable(view.generation.stage)}>
          {view.generation.stage === 'MISSING_MEDIA'
            ? 'Edit the draft to select a source-supported simulation or assign an approved demonstration for each incomplete scene.'
            : view.generation.error || readable(view.generation.status)}
        </Alert>}
        <LearningError error={pollError || (!editing && action.error)} />
        {latest && !editing && <div className="row">
          <Button variant="secondary" disabled={running || action.busy} onClick={() => setEditing(true)}>Edit as new version</Button>
          {!running && <Button variant="secondary" disabled={action.busy}
            onClick={() => action.run(() => service.generatePractical(id, current), setUpdate)}>
            {view.content ? 'Regenerate learning package' : 'Generate learning package'}
          </Button>}
          {!running && <Button variant="secondary" disabled={action.busy}
            onClick={() => action.run(() => service.generate(id, current, false), setUpdate)}>Generate theory only</Button>}
          {!running && view.version.videoAvailable && <Button variant="secondary" disabled={action.busy}
            onClick={() => action.run(() => service.edit(id, {
              version: current, metadata: view.version.metadata, rerenderVideo: true,
            }), setUpdate)}>Rerender saved video</Button>}
          {running && <Button variant="secondary" disabled={action.busy}
            onClick={() => action.run(() => service.cancelGeneration(id, current), setUpdate)}>Cancel generation</Button>}
          {view.generation?.status === 'FAILED' && <Button variant="secondary" disabled={action.busy}
            onClick={() => action.run(() => service.generate(id, current, true), setUpdate)}>
            {view.content ? 'Retry video rendering' : 'Retry generation'}
          </Button>}
          {contentStage === 'DRAFT' && view.version.videoAvailable && !running &&
            <Button disabled={action.busy} onClick={() => command('SUBMIT')}>Submit for Trainer review</Button>}
        </div>}
        {canReview && !editing && <>
          <Textarea label="Review comments" hint="Enter a reason before rejecting or requesting revisions." value={comments}
            maxLength={2000} onChange={event => setComments(event.target.value)} />
          <div className="row">
            <Button disabled={action.busy} onClick={() => command('APPROVE')}>{role === 'MANAGER' ? 'Give final approval' : 'Approve technical content'}</Button>
            <Button variant="secondary" disabled={action.busy || !comments.trim()} onClick={() => command('REQUEST_REVISION')}>Request revisions</Button>
            <Button variant="danger" disabled={action.busy || !comments.trim()} onClick={() => command('REJECT')}>Reject version</Button>
          </div>
        </>}
        <LearningAudit entries={view.reviews} />
      </div></Card>
      {editing ? <LearningResourceEditor key={current} manager={role === 'MANAGER'} view={view} action={action}
        onCancel={() => setEditing(false)} onSave={(details, source) =>
          action.run(() => service.edit(id, details, source), saved => { setUpdate(saved); setEditing(false) })} /> :
        <>
          <Card title={view.content?.tutorial ? 'Source and practical video' : 'Source and theory video'}>
            <LearningMedia key={current} load={kind => service.staffMedia(id, current, kind)}
              filename={view.version.sourceName} video={view.version.videoAvailable} practical={Boolean(view.content?.tutorial)} /></Card>
          {view.content && <Preview content={view.content} />}
          {view.usages.length > 0 && <Card title="Program usage history"><ul className="stack">
            {view.usages.map(usage => <li key={usage.id}>
              <Button variant="ghost" to={`/workspace/${role.toLowerCase()}/training/programs/${usage.programId}?tab=learning`}>{usage.programName}</Button>
              <span>Version {usage.resourceVersion} · </span><LearningStatus value={usage.status} />
            </li>)}
          </ul></Card>}
        </>}
    </>}
  </div>
}

export default function LearningResourceDetailsPage() {
  const { recordId } = useParams()
  const [query] = useSearchParams()
  const version = query.get('version')
  const linkedVersion = /^[1-9]\d{0,8}$/.test(version ?? '') ? Number(version) : null
  return <ResourceDetails key={`${recordId}-${linkedVersion}`} id={recordId} linkedVersion={linkedVersion} />
}
