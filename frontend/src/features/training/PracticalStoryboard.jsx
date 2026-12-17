import { useState } from 'react'
import { Alert, Button, Card, Input, Select, Textarea } from '../../components/ui/index.js'
import { SourceReferences } from './LearningShared.jsx'
import { useLearningService } from './learningService.js'
import { useTrainingRead } from './useTrainingRead.js'
import { ReadState } from './TrainingReadComponents.jsx'

const newScene = () => ({
  title: '', action: '', narration: '', quality: '', safety: '', mistake: '', correction: '',
  mediaRequirement: '', demonstration: null, comparison: null, visual: null, animation: null,
  sources: [{ page: 1, quote: '' }],
})
const sceneFields = [
  ['title', 'Title', 85, true], ['action', 'Action', 200, true], ['narration', 'Narration', 620, true],
  ['quality', 'Measurement or quality check', 150, true], ['safety', 'Safety note', 180, false],
  ['mistake', 'Common mistake', 180, false], ['correction', 'Correction', 240, false],
  ['mediaRequirement', 'Demonstration needed', 240, true],
]
const purpose = [
  ['demonstration', 'Approved correct demonstration', 'CORRECT'],
  ['comparison', 'Approved mistake comparison', 'MISTAKE'],
  ['visual', 'Approved reference image or diagram', 'REFERENCE'],
]
const simulations = {
  PREPARE: ['Prepare the station', 'INSPECT', 'WIPE', 'CHECK_DRY'],
  DOSE_GRIND: ['Dose and grind', 'SET_SCALE', 'ADD_GROUNDS', 'CHECK_DOSE'],
  DISTRIBUTE_TAMP: ['Distribute and tamp', 'DISTRIBUTE', 'PRESS', 'CHECK_LEVEL'],
  EXTRACT: ['Extract and record', 'LOCK', 'POUR', 'RECORD_YIELD'],
  TROUBLESHOOT: ['Troubleshoot the shot', 'COMPARE_FLOW', 'ADJUST_GRIND', 'RECORD_CHANGE'],
  CLEAN_PRACTICE: ['Clean and practice', 'DISCARD_PUCK', 'CLEAN', 'RECORD_PRACTICE'],
  STEAM_MILK: ['Prepare and steam milk', 'PREPARE_PITCHER', 'AERATE', 'TEXTURE'],
  CHECK_MICROFOAM: ['Inspect microfoam', 'COMPARE_TEXTURE', 'SWIRL_PITCHER', 'CHECK_MICROFOAM'],
  ASSEMBLE_BEVERAGE: ['Assemble an espresso and milk beverage', 'MEASURE_INGREDIENTS', 'POUR_MILK', 'INSPECT_BEVERAGE'],
  CLEAN_STEAM_WAND: ['Clean the steam wand', 'STOP_STEAM', 'WIPE_WAND', 'PURGE_WAND'],
  CLEAN_GRINDER: ['Clean accessible grinder surfaces', 'ISOLATE_GRINDER', 'BRUSH_GRINDER', 'CHECK_GRINDER'],
}

function SimulationEditor({ animation, onChange }) {
  const select = event => {
    const technique = event.target.value
    onChange(technique ? { technique, beats: simulations[technique].slice(1)
      .map(action => ({ action, seconds: 5, narration: '' })) } : null)
  }
  const changeBeat = (index, patch) => onChange({ ...animation,
    beats: animation.beats.map((beat, position) => position === index ? { ...beat, ...patch } : beat) })
  return <div className="stack">
    <Select label="Procedural simulation" value={animation?.technique ?? ''} onChange={select}>
      <option value="">No simulation</option>
      {Object.entries(simulations).map(([key, [title]]) => <option key={key} value={key}>{title}</option>)}
    </Select>
    {animation?.beats.map((beat, index) => <div className="learning-filter" key={beat.action}>
      <Input type="number" min={2} max={12} required label={`${beat.action.replaceAll('_', ' ')} minimum seconds`}
        value={beat.seconds} onChange={event => changeBeat(index, { seconds: Number(event.target.value) })} />
      <Textarea required maxLength={200} label={`${beat.action.replaceAll('_', ' ')} narration`}
        value={beat.narration} onChange={event => changeBeat(index, { narration: event.target.value })} />
    </div>)}
  </div>
}

export function PracticalStoryboardEditor({ value, skills, onChange }) {
  if (!value) return <Button variant="secondary" onClick={() =>
    onChange({ objectives: [''], equipment: [''], practice: [''], scenes: [newScene(), newScene()] })}>
    Add a practical storyboard
  </Button>
  return <StoryboardFields value={value} skills={skills} onChange={onChange} />
}

function StoryboardFields({ value, skills, onChange }) {
  const service = useLearningService()
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState('')
  const read = useTrainingRead(service, 'practicalMedia', [filter, skills.length === 1 ? skills[0] : null])
  const assets = (read.data ?? []).filter(asset => asset.status === 'APPROVED' && skills.includes(asset.details.skillId))
  const updateScene = (index, patch) => onChange({ ...value,
    scenes: value.scenes.map((scene, position) => position === index ? { ...scene, ...patch } : scene) })
  return <Card title="Practical storyboard"><div className="stack">
    {Object.entries({ objectives: 'Learning objectives', equipment: 'Equipment and materials', practice: 'Practice assignments' })
      .map(([key, label]) => <Textarea key={key} required label={label} hint="One item per line"
        value={value[key].join('\n')} onChange={event => onChange({ ...value, [key]: event.target.value.split('\n') })} />)}
    <div className="row">
      <Input label="Search approved media for these skills" maxLength={120} value={search} onChange={event => setSearch(event.target.value)} />
      <Button variant="secondary" onClick={() => setFilter(search)}>Search media</Button>
    </div>
    <ReadState read={read} label="Loading approved media" />
    {value.scenes.map((scene, index) => <fieldset className="learning-fieldset stack" key={index}>
      <legend>Scene {index + 1}</legend>
      {sceneFields.map(([key, label, maxLength, required]) => <Textarea key={key} label={label} maxLength={maxLength}
        required={required} rows={key === 'narration' ? 3 : 1} value={scene[key] ?? ''}
        onChange={event => updateScene(index, { [key]: event.target.value })} />)}
      <SimulationEditor animation={scene.animation} onChange={animation => updateScene(index, { animation })} />
      {purpose.map(([key, label, classification]) => {
        const options = assets.filter(asset => asset.details.classification === classification)
        return <Select key={key} label={label} value={scene[key] ?? ''}
          onChange={event => updateScene(index, { [key]: event.target.value || null })}>
          <option value="">{key === 'demonstration' && !scene.animation ? 'No approved footage' : 'None'}</option>
          {scene[key] && !options.some(asset => asset.id === scene[key]) && <option value={scene[key]}>Retain current assignment</option>}
          {options.map(asset => <option key={asset.id} value={asset.id}>{asset.details.technique} · {asset.details.author}</option>)}
        </Select>
      })}
      {scene.sources.map((source, position) => <div className="learning-filter" key={position}>
        <Input required type="number" min={1} label="PDF page" value={source.page} onChange={event =>
          updateScene(index, { sources: scene.sources.map((item, i) => position === i ? { ...item, page: Number(event.target.value) } : item) })} />
        <Input required minLength={12} maxLength={360} label="Exact PDF quotation" value={source.quote} onChange={event =>
          updateScene(index, { sources: scene.sources.map((item, i) => position === i ? { ...item, quote: event.target.value } : item) })} />
        {scene.sources.length > 1 && <Button variant="ghost" onClick={() =>
          updateScene(index, { sources: scene.sources.filter((_, i) => i !== position) })}>Remove citation</Button>}
      </div>)}
      <div className="row">
        {scene.sources.length < 4 && <Button variant="secondary" onClick={() =>
          updateScene(index, { sources: [...scene.sources, { page: 1, quote: '' }] })}>Add citation</Button>}
        {value.scenes.length > 2 && <Button variant="ghost" onClick={() =>
          onChange({ ...value, scenes: value.scenes.filter((_, position) => index !== position) })}>Remove scene</Button>}
      </div>
    </fieldset>)}
    {value.scenes.length < 10 && <div><Button variant="secondary" onClick={() =>
      onChange({ ...value, scenes: [...value.scenes, newScene()] })}>Add scene</Button></div>}
  </div></Card>
}

export function PracticalGuide({ tutorial, staff = false }) {
  const steps = staff ? tutorial.scenes : tutorial.steps
  return <Card title={staff ? 'Practical storyboard' : 'Practical tutorial guide'}><div className="stack">
    <h3>Learning objectives</h3><ul>{tutorial.objectives.map((item, index) => <li key={index}>{item}</li>)}</ul>
    <h3>Equipment checklist</h3><ul>{tutorial.equipment.map((item, index) => <li key={index}>
      {staff ? item : <label><input type="checkbox" /> {item}</label>}
    </li>)}</ul>
    <h3>{staff ? 'Scenes' : 'Practical steps'}</h3>
    <ol className="stack">{steps.map((step, index) => <li key={index}>
      <details open={staff || undefined}><summary>{step.title}</summary>
        {(step.animation || step.simulated) && <p><strong>Procedural simulation</strong></p>}
        <p>{step.action}</p><p>{staff && step.animation
          ? step.animation.beats.map(beat => beat.narration).join(' ') : step.narration}</p><p>{step.quality}</p>
        {step.safety && <p>Safety · {step.safety}</p>}
        {step.mistake && <p>Common mistake · {step.mistake} Correction · {step.correction}</p>}
        {staff && !step.demonstration && !step.animation &&
          <Alert tone="warning" title="No supported simulation or approved demonstration">{step.mediaRequirement}</Alert>}
        {staff && <SourceReferences sources={step.sources} />}
      </details>
    </li>)}</ol>
    <h3>Practice checklist</h3><ol>{tutorial.practice.map((item, index) => <li key={index}>
      {staff ? item : <label><input type="checkbox" /> {item}</label>}
    </li>)}</ol>
    {tutorial.mediaCredits?.length > 0 && <details><summary>Media credits</summary><ul>
      {tutorial.mediaCredits.map((credit, index) => <li key={index}>
        {credit.technique} · {credit.author} · {credit.license} · {credit.attribution}
        {credit.sourceUrl && <> · <a href={credit.sourceUrl} target="_blank" rel="noreferrer">Source</a></>}
      </li>)}
    </ul></details>}
  </div></Card>
}
