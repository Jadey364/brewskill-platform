import { useId, useState } from 'react'
import { Alert, Button, Checkbox, EmptyState, Input, LoadingSpinner } from '../../components/ui/index.js'

export default function CompetencySelector({ groups, selected, onChange, loading, error, onRetry, validationError, protectedIds = [] }) {
  const [search, setSearch] = useState('')
  const errorId = useId()
  const query = search.trim().toLocaleLowerCase()
  const available = new Set(groups.flatMap(group => group.skills.map(skill => skill.id)))
  const protectedSet = new Set(protectedIds)
  const missing = selected.filter(id => !available.has(id))
  const filtered = groups.map(group => ({ ...group, skills: group.skills.filter(skill => group.name.toLocaleLowerCase().includes(query) || skill.name.toLocaleLowerCase().includes(query)) })).filter(group => group.skills.length)
  function toggle(id, checked) { onChange(checked ? [...selected, id] : selected.filter(value => value !== id)) }
  return <div className="stack">
    <p>{selected.length} competencies selected</p>
    <Input label="Search competencies" value={search} onChange={event => setSearch(event.target.value)} placeholder="Skill or competency group" />
    {loading ? <LoadingSpinner label="Loading competency dictionary" /> : error ? <Alert tone="error"><p>{error}</p><Button variant="secondary" onClick={onRetry}>Retry competency options</Button></Alert> : <>
      {missing.length > 0 && <Alert tone="warning"><p>Some selected competencies are no longer available.</p><Button variant="secondary" disabled={missing.every(id => protectedSet.has(id))} onClick={() => onChange(selected.filter(id => available.has(id) || protectedSet.has(id)))}>Remove unavailable competencies</Button></Alert>}
      {filtered.length === 0 ? <EmptyState title={query ? 'No matching competencies' : 'No competency skills available'} description="Existing competency skills are required to create a training program." /> : filtered.map(group => <fieldset key={group.id} className="training-skill-group" aria-describedby={validationError ? errorId : undefined}>
        <legend>{group.name}</legend>
        {group.skills.map(skill => <Checkbox key={skill.id} label={skill.name} checked={selected.includes(skill.id)} hint={protectedSet.has(skill.id) ? 'Required by historical training references.' : undefined} disabled={protectedSet.has(skill.id) || !selected.includes(skill.id) && selected.length >= 1000} onChange={event => toggle(skill.id, event.target.checked)} />)}
      </fieldset>)}
    </>}
    {validationError && <p id={errorId} className="field-error" role="alert">{validationError}</p>}
  </div>
}
