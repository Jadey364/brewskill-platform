import { useState } from 'react'
import { useParams } from 'react-router-dom'
import BackButton from '../../app/components/BackButton.jsx'
import { Button, Card, DateTime, EmptyState, PageHeader, Table } from '../../components/ui/index.js'
import { useTrainingRead } from './useTrainingRead.js'
import { ReadState } from './TrainingReadComponents.jsx'
import { LearningError, LearningMedia, SourceReferences } from './LearningShared.jsx'
import { readable } from './learningFormat.js'
import { useLearningAction, useLearningService } from './learningService.js'
import { PracticalGuide } from './PracticalStoryboard.jsx'

function Results({ result }) {
  return <Card title={`Practice result · ${result.score}%`}><ol className="stack">
    {result.explanations.map((item, index) => <li key={index}>
      <strong>{item.prompt}</strong><p>Your answer · {item.options[item.choice]}</p>
      <p>Correct answer · {item.options[item.correctChoice]}</p>
      <p>{item.explanation}</p><SourceReferences sources={item.sources} />
    </li>)}
  </ol></Card>
}

function Practice({ service, program, usage }) {
  const [page, setPage] = useState(0)
  const [attempt, setAttempt] = useState(null)
  const [choices, setChoices] = useState({})
  const [result, setResult] = useState(null)
  const history = useTrainingRead(service, 'history', [program, usage, page])
  const action = useLearningAction()
  function start() {
    action.run(() => service.start(program, usage), value => {
      setAttempt(value)
      setChoices({})
      setResult(null)
    })
  }
  function submit(event) {
    event.preventDefault()
    action.run(() => service.submit(program, usage, attempt.id, attempt.questions.map((_, index) => choices[index])),
      value => { setResult(value); setAttempt(null); setPage(0); history.retry() })
  }
  return <div className="stack">
    <Card title="Theory practice quiz" actions={!attempt && <Button loading={action.busy} onClick={start}>Start practice</Button>}>
      {attempt && <form className="stack" onSubmit={submit}>
        {attempt.questions.map((question, index) => <fieldset className="learning-fieldset" key={index}>
          <legend>{index + 1}. {question.prompt}</legend>
          <small>{question.topic} · {readable(question.difficulty)}</small>
          {question.options.map((option, choice) => <label className="learning-choice" key={choice}>
            <input type="radio" name={`question-${index}`} required checked={choices[index] === choice}
              onChange={() => setChoices(current => ({ ...current, [index]: choice }))} />{option}
          </label>)}
        </fieldset>)}
        <div className="row"><Button type="submit" loading={action.busy}>Submit quiz</Button>
          <Button variant="secondary" disabled={action.busy} onClick={() => setAttempt(null)}>Close attempt</Button></div>
      </form>}
      <LearningError error={action.error} />
    </Card>
    {result && <Results result={result} />}
    <Card title="Quiz history"><ReadState read={history} label="Loading quiz history">
      {history.data && <div className="stack">
        <div className="row"><span>Latest score · {history.data.latestScore == null ? '—' : `${history.data.latestScore}%`}</span>
          <span>Best score · {history.data.bestScore == null ? '—' : `${history.data.bestScore}%`}</span></div>
        <Table caption="Knowledge coverage" rows={history.data.coverage} getRowKey={item => item.topic} columns={[
          { key: 'topic', header: 'Topic', rowHeader: true },
          { key: 'answeredQuestions', header: 'Practiced', render: item => `${item.answeredQuestions} of ${item.totalQuestions}` },
          { key: 'correctQuestions', header: 'Correct on latest answer' },
        ]} />
        {history.data.attempts.length ? <Table caption="Submitted practice attempts" rows={history.data.attempts} columns={[
          { key: 'submittedAt', header: 'Submitted', layout: 'timestamp', rowHeader: true, render: item => <DateTime value={item.submittedAt} /> },
          { key: 'score', header: 'Score', render: item => `${item.score}%` },
          { key: 'result', header: 'Answers', render: item => <Button variant="ghost" disabled={action.busy}
            onClick={() => action.run(() => service.result(program, usage, item.id), setResult)}>Review answers</Button> },
        ]} /> : <EmptyState title="No submitted attempts" description="Finish a practice quiz to see results here." />}
        <div className="row"><Button variant="secondary" disabled={!page} onClick={() => setPage(value => value - 1)}>Previous page</Button>
          <Button variant="secondary" disabled={!history.data.hasMore} onClick={() => setPage(value => value + 1)}>Next page</Button></div>
      </div>}
    </ReadState></Card>
  </div>
}

function LearningPage({ program, usage }) {
  const service = useLearningService()
  const read = useTrainingRead(service, 'learn', [program, usage])
  const action = useLearningAction()
  const [changed, setChanged] = useState(null)
  const data = read.data
  const progress = changed ?? data?.progress
  const save = input => action.run(() => service.progress(program, usage, input), setChanged)
  return <div className="stack stack-lg">
    <div><BackButton to={`/workspace/barista/training/assigned-programs/${program}?tab=learning`} /></div>
    <PageHeader title={data?.usage.name ?? 'Online Learning'} description={data?.usage.description} />
    <ReadState read={read} label="Loading learning resource">
      {data && <>
        <Card title={data.tutorial ? 'Practical demonstration' : 'Theory video'}
          description={progress.videoCompleted ? 'Video completed' : 'Watch and replay at your own pace.'}>
          <LearningMedia load={kind => service.learnerMedia(program, usage, kind)} video={data.videoAvailable}
            practical={Boolean(data.tutorial)} initialPosition={progress.videoPosition}
            onActivity={(videoPosition, videoCompleted) => save({ videoPosition, videoCompleted })} />
        </Card>
        {data.tutorial && <PracticalGuide tutorial={data.tutorial} />}
        <Card title="Theory lessons" description={`${progress.lessonsRead.length} of ${data.lessons.length} read`}>
          <div className="stack">{data.lessons.map((lesson, index) => <details key={index}>
            <summary>{lesson.title}{progress.lessonsRead.includes(index) ? ' · Read' : ''}</summary>
            <p className="learning-prose">{lesson.text}</p><SourceReferences sources={lesson.sources} />
            {!progress.lessonsRead.includes(index) && <Button variant="secondary" disabled={action.busy}
              onClick={() => save({ lesson: index })}>Mark lesson as read</Button>}
          </details>)}</div>
          <LearningError error={action.error} />
        </Card>
        <Practice service={service} program={program} usage={usage} />
      </>}
    </ReadState>
  </div>
}

export default function BaristaLearningPage() {
  const { recordId, usageId } = useParams()
  return <LearningPage key={`${recordId}-${usageId}`} program={recordId} usage={usageId} />
}
