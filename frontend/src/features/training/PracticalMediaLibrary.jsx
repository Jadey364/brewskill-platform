import { useEffect, useState } from 'react'
import { Button, Card, Input, Select, Textarea } from '../../components/ui/index.js'
import { LearningError, LearningStatus } from './LearningShared.jsx'
import { ReadState } from './TrainingReadComponents.jsx'
import { useTrainingRead } from './useTrainingRead.js'
import { useLearningAction } from './learningService.js'

const initial = {
  skillId: '', technique: '', description: '', classification: 'CORRECT', tags: '',
  author: '', license: '', attribution: '', sourceUrl: '',
}

export default function PracticalMediaLibrary({ service, groups, manager, userId }) {
  const action = useLearningAction()
  const [query, setQuery] = useState('')
  const [search, setSearch] = useState('')
  const [skill, setSkill] = useState('')
  const [details, setDetails] = useState(initial)
  const [file, setFile] = useState(null)
  const [preview, setPreview] = useState(null)
  const [review, setReview] = useState(null)
  const [reason, setReason] = useState('')
  const [error, setError] = useState(null)
  const read = useTrainingRead(service, 'practicalMedia', [search, skill])
  const fields = (key, label, maxLength, required = true) => ({
    label, maxLength, required, value: details[key],
    onChange: event => setDetails(current => ({ ...current, [key]: event.target.value })),
  })
  const skillOptions = groups.map(group => <optgroup key={group.id} label={group.name}>
    {group.skills.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}
  </optgroup>)
  useEffect(() => () => { if (preview) URL.revokeObjectURL(preview.url) }, [preview])
  function upload(event) {
    event.preventDefault()
    setError(null)
    if (file?.size > 10 * 1024 * 1024) return setError('The file must not exceed 10 MiB.')
    const form = event.currentTarget
    action.run(() => service.uploadPractical({ ...details, skillId: Number(details.skillId) }, file), () => {
      form.reset()
      setDetails(initial)
      setFile(null)
      read.retry()
    })
  }
  function decide(decision) {
    action.run(() => service.reviewPractical(review, { action: decision, comments: reason }), () => {
      setReview(null)
      setReason('')
      read.retry()
    })
  }
  return <Card title="Practical media library"><div className="stack">
    <form className="row" onSubmit={event => { event.preventDefault(); setSearch(query) }}>
      <Input label="Search technique or tags" value={query} maxLength={120} onChange={event => setQuery(event.target.value)} />
      <Select label="Filter by skill" value={skill} onChange={event => setSkill(event.target.value)}>
        <option value="">All skills</option>{skillOptions}
      </Select>
      <Button variant="secondary" type="submit">Search</Button>
    </form>
    <details><summary>Upload demonstration or reference</summary>
      <form className="stack" onSubmit={upload}>
        <Select {...fields('skillId', 'Skill')}><option value="">Choose a skill</option>{skillOptions}</Select>
        <Input {...fields('technique', 'Technique', 120)} />
        <Textarea {...fields('description', 'What the media demonstrates', 600)} rows={3} />
        <Select {...fields('classification', 'Classification')}>
          <option value="CORRECT">Correct technique video</option><option value="MISTAKE">Common mistake video</option>
          <option value="REFERENCE">Reference image or diagram</option>
        </Select>
        <Input {...fields('tags', 'Search tags', 200)} /><Input {...fields('author', 'Author', 160)} />
        <Input {...fields('license', 'License or ownership rights', 160)} />
        <Input {...fields('attribution', 'Required attribution', 400)} />
        <Input {...fields('sourceUrl', 'Source HTTPS URL', 600, false)} type="url" />
        <Input label="Media file" type="file" required accept="video/mp4,image/png,image/jpeg"
          hint="H.264 MP4 up to 60 seconds, PNG or JPEG. Maximum 10 MiB." onChange={event => setFile(event.target.files?.[0])} />
        <label><input type="checkbox" required /> I own this media or have permission to use it for training.</label>
        <div><Button type="submit" loading={action.busy}>Upload for review</Button></div>
      </form>
    </details>
    <LearningError error={error || action.error} />
    <ReadState read={read} label="Loading practical media">
      {read.data?.length === 0 && <p>No matching practical media.</p>}
      <ul className="stack">{(read.data ?? []).map(asset => <li key={asset.id}>
        <strong>{asset.details.technique}</strong> <LearningStatus value={asset.status} />
        <p>{asset.details.description}</p><p>{asset.details.attribution} · {asset.details.license}</p>
        <div className="row">
          <Button variant="secondary" disabled={action.busy} onClick={() =>
            action.run(() => service.previewPractical(asset.id), blob => setPreview({ asset, url: URL.createObjectURL(blob) }))}>
            Preview media
          </Button>
          {manager && asset.ownerId !== userId && asset.status === 'DRAFT' &&
            <Button variant="secondary" onClick={() => { setReview(asset.id); setReason('') }}>Review media</Button>}
        </div>
        {preview?.asset.id === asset.id && (asset.kind === 'VIDEO'
          ? <video className="learning-video" controls src={preview.url} />
          : <img className="learning-video" src={preview.url} alt={asset.details.technique} />)}
        {review === asset.id && <div className="stack">
          <Textarea label="Media review reason" maxLength={2000} value={reason} onChange={event => setReason(event.target.value)} />
          <div className="row"><Button disabled={action.busy} onClick={() => decide('APPROVE')}>Approve media</Button>
            <Button variant="danger" disabled={action.busy || !reason.trim()} onClick={() => decide('REJECT')}>Reject media</Button></div>
        </div>}
        {asset.reviewNote && <p>Review note · {asset.reviewNote}</p>}
      </li>)}</ul>
    </ReadState>
  </div></Card>
}
