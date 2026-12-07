import { Button, Input, Textarea } from '../../components/ui/index.js'

export default function RubricEditor({ criterion, index, scale, onChange }) {
  const guide = criterion.scoringGuide ?? []
  function update(position, field, value) { onChange(guide.map((band, i) => i === position ? { ...band, [field]: value } : band)) }
  function configure() {
    const bounds = scale === 'ONE_TO_FIVE' ? [[1, 1], [2, 2], [3, 3], [4, 4], [5, 5]] : [[0, 40], [40, 60], [60, 80], [80, 90], [90, 100]]
    onChange(bounds.map(([minimum, maximum]) => ({ minimum, maximum, level: '', description: '' })))
  }
  return <details>
    <summary>Scoring Guide for Criterion {index + 1}{guide.length ? ' · Configured' : ' · Optional'}</summary>
    <div className="stack">
      <p className="text-muted">Describe observable performance. Guides do not change scoring or passing thresholds. {scale === 'ZERO_TO_HUNDRED' && 'Ranges include the lower boundary and exclude the upper boundary, except 100 in the final range.'}</p>
      {!guide.length ? <Button variant="secondary" onClick={configure}>Configure Scoring Guide</Button> : <>
        {guide.map((band, position) => <fieldset className="competency-criteria-fields" key={position}>
          <legend>Band {position + 1}</legend>
          <div className="grid-two"><Input type="number" label={`Criterion ${index + 1} Band ${position + 1} Minimum`} value={band.minimum} min={scale === 'ONE_TO_FIVE' ? 1 : 0} max={scale === 'ONE_TO_FIVE' ? 5 : 100} step="any" readOnly={scale === 'ONE_TO_FIVE'} onChange={e => update(position, 'minimum', e.target.value)} />
            <Input type="number" label={`Criterion ${index + 1} Band ${position + 1} Maximum`} value={band.maximum} min={scale === 'ONE_TO_FIVE' ? 1 : 0} max={scale === 'ONE_TO_FIVE' ? 5 : 100} step="any" readOnly={scale === 'ONE_TO_FIVE'} onChange={e => update(position, 'maximum', e.target.value)} /></div>
          <Input label={`Criterion ${index + 1} Band ${position + 1} Level`} required maxLength={200} value={band.level} onChange={e => update(position, 'level', e.target.value)} />
          <Textarea label={`Criterion ${index + 1} Band ${position + 1} Description`} required maxLength={2000} rows={2} value={band.description} onChange={e => update(position, 'description', e.target.value)} />
          {scale === 'ZERO_TO_HUNDRED' && <Button variant="ghost" onClick={() => onChange(guide.filter((_, i) => i !== position))}>Remove Band {position + 1}</Button>}
        </fieldset>)}
        {scale === 'ZERO_TO_HUNDRED' && <Button variant="secondary" disabled={guide.length >= 100} onClick={() => onChange([...guide, { minimum: guide.at(-1).maximum, maximum: 100, level: '', description: '' }])}>Add Scoring Band</Button>}
        <Button variant="ghost" onClick={() => onChange([])}>Remove Scoring Guide</Button>
      </>}
    </div>
  </details>
}
