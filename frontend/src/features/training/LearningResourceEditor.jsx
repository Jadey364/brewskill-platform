import { useState } from 'react'
import { Button, Card, Input, Select, Textarea } from '../../components/ui/index.js'
import CompetencySelector from './CompetencySelector.jsx'
import TrainerSelector from './TrainerSelector.jsx'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { LearningError } from './LearningShared.jsx'
import { PracticalStoryboardEditor } from './PracticalStoryboard.jsx'

const citation = () => ({ page: 1, quote: '' })
const templates = {
  lessons: () => ({ title: '', text: '', sources: [citation()] }),
  slides: () => ({ title: '', points: [''], narration: '', sources: [citation()] }),
  questions: () => ({ prompt: '', topic: '', difficulty: 'MEDIUM', options: ['', ''], correctOption: 0, explanation: '', sources: [citation()] }),
}
const types = { lessons: 'Lesson', slides: 'Slide', questions: 'Question' }
const difficulties = ['EASY', 'MEDIUM', 'HARD']
const replace = (items, index, value) => items.map((item, position) => position === index ? value : item)
const without = (items, index) => items.filter((_, position) => position !== index)

function Citations({ values, onChange }) {
  return <fieldset className="learning-fieldset"><legend>Source references</legend>
    {values.map((value, index) => <div className="learning-filter" key={index}>
      <Input type="number" min={1} required label={`PDF page ${index + 1}`} value={value.page}
        onChange={event => onChange(replace(values, index, { ...value, page: Number(event.target.value) }))} />
      <Input required label={`Exact quotation ${index + 1}`} value={value.quote} maxLength={360}
        onChange={event => onChange(replace(values, index, { ...value, quote: event.target.value }))} />
      {values.length > 1 && <Button variant="ghost" onClick={() => onChange(without(values, index))}>Remove reference</Button>}
    </div>)}
    {values.length < 4 && <div><Button variant="secondary" onClick={() => onChange([...values, citation()])}>Add reference</Button></div>}
  </fieldset>
}

function TextItems({ values, label, max, limit, minimum = 1, onChange, onRemove }) {
  return <div className="stack">
    {values.map((value, index) => <div className="learning-filter" key={index}>
      <Input required label={`${label} ${index + 1}`} maxLength={max} value={value}
        onChange={event => onChange(replace(values, index, event.target.value))} />
      {values.length > minimum && <Button variant="ghost" onClick={() => {
        const remaining = without(values, index)
        if (onRemove) onRemove(index, remaining)
        else onChange(remaining)
      }}>Remove {label.toLowerCase()}</Button>}
    </div>)}
    {values.length < limit && <div><Button variant="secondary" onClick={() => onChange([...values, ''])}>Add {label.toLowerCase()}</Button></div>}
  </div>
}

function ItemFields({ kind, item, onChange }) {
  const update = patch => onChange({ ...item, ...patch })
  const field = (fieldName, label, maxLength) => ({
    label, maxLength, required: true, value: item[fieldName], onChange: event => update({ [fieldName]: event.target.value }),
  })
  return <>
    {kind !== 'questions' && <Input {...field('title', 'Title', kind === 'slides' ? 85 : 120)} />}
    {kind === 'lessons' && <Textarea {...field('text', 'Theory text', 3600)} rows={5} />}
    {kind === 'slides' && <>
      <TextItems label="Slide point" max={90} limit={4} values={item.points} onChange={points => update({ points })} />
      <Textarea {...field('narration', 'Narration', 380)} rows={3} />
    </>}
    {kind === 'questions' && <>
      <Input {...field('prompt', 'Question text', 500)} />
      <div className="learning-filter">
        <Input {...field('topic', 'Topic', 80)} />
        <Select label="Difficulty" value={item.difficulty} onChange={event => update({ difficulty: event.target.value })}>
          {difficulties.map(value => <option key={value} value={value}>{value}</option>)}
        </Select>
      </div>
      <TextItems label="Answer option" max={240} limit={6} minimum={2} values={item.options}
        onChange={options => update({ options })}
        onRemove={(index, options) => update({ options, correctOption: index === item.correctOption ? 0 : item.correctOption - (index < item.correctOption ? 1 : 0) })} />
      <Select label="Correct answer" value={item.correctOption} onChange={event => update({ correctOption: Number(event.target.value) })}>
        {item.options.map((option, index) => <option key={index} value={index}>Option {index + 1}{option && ` · ${option}`}</option>)}
      </Select>
      <Textarea {...field('explanation', 'Answer explanation', 800)} rows={3} />
    </>}
    <Citations values={item.sources} onChange={sources => update({ sources })} />
  </>
}

function QuizSettings({ content, onChange }) {
  const { quizRules } = content
  const topics = [...new Map(content.questions.filter(question => question.topic.trim())
    .map(question => [question.topic.trim().toLowerCase(), question.topic.trim()])).values()]
  const update = patch => onChange({ ...content, quizRules: { ...quizRules, ...patch } })
  return <Card title="Practice quiz rules">
    <div className="stack">
      <Input label="Questions per attempt" type="number" min={1} max={30} required value={quizRules.count}
        onChange={event => update({ count: Number(event.target.value) })} />
      {topics.length > 0 && <fieldset className="learning-fieldset"><legend>Minimum questions per topic</legend>
        <div className="learning-filter">{topics.map(topic => <Input key={topic} label={topic} type="number" min={0} max={30}
          value={quizRules.topicMinimums[topic.toLowerCase()] ?? 0}
          onChange={event => {
            const topicMinimums = { ...quizRules.topicMinimums }
            if (Number(event.target.value) > 0) topicMinimums[topic.toLowerCase()] = Number(event.target.value)
            else delete topicMinimums[topic.toLowerCase()]
            update({ topicMinimums })
          }} />)}</div>
      </fieldset>}
      <fieldset className="learning-fieldset"><legend>Exact difficulty counts</legend>
        <div className="learning-filter">{difficulties.map(difficulty => <Input key={difficulty} label={difficulty} type="number"
          min={0} max={30} value={quizRules.difficultyCounts[difficulty] ?? ''}
          onChange={event => {
            const difficultyCounts = { ...quizRules.difficultyCounts }
            if (event.target.value === '') delete difficultyCounts[difficulty]
            else difficultyCounts[difficulty] = Number(event.target.value)
            update({ difficultyCounts })
          }} />)}</div>
        <p>Leave all difficulty counts blank for a flexible mix.</p>
      </fieldset>
    </div>
  </Card>
}

function EditContent({ value, onChange }) {
  const [kind, setKind] = useState('lessons')
  const [index, setIndex] = useState(0)
  const items = value[kind]
  const selected = items[index]
  const label = types[kind]
  const minimum = kind === 'lessons' ? 1 : 2
  return <div className="stack">
    <Card title="Edit learning content">
      <div className="stack">
        <div className="learning-filter">
          <Select label="Content section" value={kind} onChange={event => { setKind(event.target.value); setIndex(0) }}>
            <option value="lessons">Theory lessons</option><option value="slides">Video slides</option><option value="questions">Question bank</option>
          </Select>
          <Select label={label} value={index} onChange={event => setIndex(Number(event.target.value))}>
            {items.map((item, position) => <option key={position} value={position}>{position + 1} · {item.title || item.prompt || `New ${label.toLowerCase()}`}</option>)}
          </Select>
        </div>
        <ItemFields kind={kind} item={selected} onChange={item => onChange({ ...value, [kind]: replace(items, index, item) })} />
        <div className="row">
          {items.length < (kind === 'questions' ? 120 : 12) && <Button variant="secondary" onClick={() => {
            onChange({ ...value, [kind]: [...items, templates[kind]()] }); setIndex(items.length)
          }}>Add {label.toLowerCase()}</Button>}
          {items.length > minimum && <Button variant="ghost" onClick={() => {
            onChange({ ...value, [kind]: without(items, index) }); setIndex(Math.max(0, index - 1))
          }}>Remove {label.toLowerCase()}</Button>}
        </div>
      </div>
    </Card>
    <QuizSettings content={value} onChange={onChange} />
  </div>
}

export default function LearningResourceEditor({ manager, view, onSave, onCancel, action }) {
  const training = useTrainingService()
  const dictionary = useTrainingRead(training, 'dictionary', [])
  const [metadata, setMetadata] = useState(view?.version.metadata ?? { name: '', description: '', category: '', skillIds: [] })
  const [trainer, setTrainer] = useState(null)
  const [source, setSource] = useState(null)
  const [content, setContent] = useState(view?.content ?? null)
  const [error, setError] = useState(null)
  const metadataField = (key, label, maxLength) => ({
    label, maxLength, required: true, value: metadata[key],
    onChange: event => setMetadata(current => ({ ...current, [key]: event.target.value })),
  })
  function submit(event) {
    event.preventDefault()
    setError(null)
    if (!metadata.skillIds.length) return setError('Select at least one competency skill.')
    if (source?.size > 2 * 1024 * 1024) return setError('The source PDF must not exceed 2 MB.')
    const topics = new Set(content?.questions.map(question => question.topic.trim().toLowerCase()) ?? [])
    const tutorial = content?.tutorial
    const cleaned = content && { ...content, quizRules: { ...content.quizRules, topicMinimums:
      Object.fromEntries(Object.entries(content.quizRules.topicMinimums).filter(([topic]) => topics.has(topic.toLowerCase()))) },
    tutorial: tutorial && { ...tutorial, ...Object.fromEntries(['equipment', 'objectives', 'practice'].map(key =>
      [key, tutorial[key].map(item => item.trim()).filter(Boolean)])) } }
    onSave({ metadata, version: view?.version.version, responsibleTrainerId: trainer?.id,
      content: source || content === view?.content ? null : cleaned }, source)
  }
  return <form className="stack learning-form" onSubmit={submit}>
    <Card title={view ? 'New resource version' : 'Create learning resource'}>
      <div className="stack">
        <Input {...metadataField('name', 'Resource name', 160)} />
        <Textarea {...metadataField('description', 'Description', 4000)} rows={3} />
        <Input {...metadataField('category', 'Category', 80)} />
        {manager && !view && <TrainerSelector service={training} selected={trainer} onChange={setTrainer} />}
        <CompetencySelector groups={dictionary.data ?? []} selected={metadata.skillIds}
          onChange={skillIds => setMetadata(current => ({ ...current, skillIds }))}
          loading={dictionary.loading} error={dictionary.error?.message} onRetry={dictionary.retry} />
        <Input label={view ? 'Replace source PDF' : 'Source PDF'} type="file" accept=".pdf,application/pdf"
          required={!view} hint="Text-based PDF, up to 2 MB." onChange={event => setSource(event.target.files?.[0] ?? null)} />
        {view && source && <p>The new version will use this PDF and require fresh generation.</p>}
      </div>
    </Card>
    {content && !source && <>
      <PracticalStoryboardEditor value={content.tutorial} skills={metadata.skillIds}
        onChange={tutorial => setContent(current => ({ ...current, tutorial }))} />
      <EditContent value={content} onChange={setContent} />
    </>}
    <LearningError error={error || action.error} />
    <div className="row"><Button type="submit" loading={action.busy}>{view ? 'Save new draft version' : 'Create draft'}</Button>
      <Button variant="secondary" onClick={onCancel} disabled={action.busy}>Cancel</Button></div>
  </form>
}
