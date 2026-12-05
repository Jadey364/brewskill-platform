import { useEffect, useMemo, useState } from 'react'
import { Alert, Badge, Button, Card, EmptyState, Input, LoadingSpinner, PageHeader, Select } from '../../components/ui/index.js'
import { useAuth } from '../auth/useAuth.js'
import { createCompetencyService } from './service.js'
import { effectiveActive, libraryView } from './library.js'
import GroupDialog from './GroupDialog.jsx'
import SkillDialog from './SkillDialog.jsx'
import DeleteSkillDialog from './DeleteSkillDialog.jsx'
import DefinitionActionDialog from './DefinitionActionDialog.jsx'
import './competency.css'

const defaults = { query: '', status: 'ALL', scale: 'ALL', sort: 'NAME_ASC' }
export default function CompetencyModelsPage() {
  const { request } = useAuth()
  const service = useMemo(() => createCompetencyService(request), [request])
  const [library, setLibrary] = useState({ groups: [], skills: [], usage: [] })
  const [selectedId, setSelectedId] = useState(null)
  const [state, setState] = useState({ loading: true, error: '' })
  const [revision, setRevision] = useState(0)
  const [filters, setFilters] = useState(defaults)
  const [dialog, setDialog] = useState(null)
  const [notice, setNotice] = useState('')
  const visible = useMemo(() => libraryView(library.groups, library.skills, filters), [library, filters])
  const selected = visible.find(group => group.id === selectedId) ?? visible[0]
  const groupId = selected?.id
  const usageById = new Map(library.usage.map(usage => [usage.skillId, usage]))
  const members = library.skills.filter(skill => skill.groupId === groupId)
  useEffect(() => {
    let active = true
    service.workspace().then(data => { if (active) { setLibrary(data); setState({ loading: false, error: '' }) } })
      .catch(error => { if (active) setState({ loading: false, error: error.message }) })
    return () => { active = false }
  }, [service, revision])
  function refresh() { setState({ loading: true, error: '' }); setRevision(current => current + 1) }
  function completed(message) { setDialog(null); setNotice(message); refresh() }
  async function saveGroup(input) {
    const saved = await service.saveGroup(dialog.group, input); setSelectedId(saved.id)
    completed(dialog.group ? 'Competency group updated successfully.' : 'Competency group added successfully.')
  }
  async function saveSkill(input) {
    await service.saveSkill(groupId, dialog.skill, input)
    completed(dialog.skill ? 'Skill updated successfully.' : 'Skill added successfully.')
  }
  async function performAction(input) {
    const { action, kind, record } = dialog
    if (action === 'Duplicate') {
      const saved = await service.duplicate(kind, record.id, input)
      if (kind === 'Group') { setSelectedId(saved.id); setFilters(defaults) }
    } else if (action === 'Delete') await service.deleteGroup(record)
    else await service.changeStatus(kind, record, action === 'Archive' ? 'ARCHIVED' : 'ACTIVE')
    const past = { Duplicate: 'duplicated', Delete: 'deleted', Archive: 'archived', Restore: 'restored' }
    completed(`${kind} ${past[action]} successfully.`)
  }
  function action(action, kind, record, blockers = []) { setDialog({ type: 'action', action, kind, record, blockers }) }
  function filter(field, value) {
    const next = { ...filters, [field]: value }
    const nextVisible = libraryView(library.groups, library.skills, next)
    setSelectedId(nextVisible.some(group => group.id === groupId) ? groupId : nextVisible[0]?.id ?? null)
    setFilters(next)
  }
  function resetFilters() { setSelectedId(groupId ?? null); setFilters(defaults) }
  const filtered = Object.keys(defaults).some(key => filters[key] !== defaults[key])
  return <div className="stack stack-lg">
    <PageHeader title="Competency Models" description="Define and manage your barista competency framework." actions={<Button disabled={state.loading} onClick={() => { setNotice(''); setDialog({ type: 'group', group: null }) }}>+ New Competency Group</Button>} />
    {notice && <Alert tone="success" onDismiss={() => setNotice('')}>{notice}</Alert>}
    {state.error && <Alert tone="error"><div className="stack"><p>{state.error}</p><Button variant="secondary" onClick={refresh}>Retry loading models</Button></div></Alert>}
    {state.loading && <LoadingSpinner label="Loading competency library" />}
    {!state.loading && !state.error && <>
      <div className="row competency-summary" aria-label="Entire library totals"><span><strong>{library.groups.length}</strong> Total Groups</span><span><strong>{library.skills.length}</strong> Total Skills</span><span><strong>{library.skills.reduce((sum, skill) => sum + skill.criteria.length, 0)}</strong> Total Assessment Criteria</span><span className="text-muted">Entire library, including archived records</span></div>
      <div className="competency-toolbar">
        <Input label="Search Groups or Skills" type="search" value={filters.query} onChange={e => filter('query', e.target.value)} />
        <Select label="Status" value={filters.status} onChange={e => filter('status', e.target.value)}><option value="ALL">All statuses</option><option value="ACTIVE">Active</option><option value="ARCHIVED">Archived</option></Select>
        <Select label="Filter by Scoring Scale" value={filters.scale} onChange={e => filter('scale', e.target.value)}><option value="ALL">All scales</option><option value="ONE_TO_FIVE">1–5</option><option value="ZERO_TO_HUNDRED">0–100</option></Select>
        <Select label="Sort" value={filters.sort} onChange={e => filter('sort', e.target.value)}><option value="NAME_ASC">Name: A–Z</option><option value="NAME_DESC">Name: Z–A</option><option value="CREATED">Recently created</option><option value="UPDATED">Recently updated</option></Select>
        {filtered && <Button variant="ghost" onClick={resetFilters}>Reset Filters</Button>}
      </div>
      <div className="competency-panels">
        <Card title="Competency Groups" headingLevel={2}>
          {library.groups.length === 0 && <EmptyState title="No competency groups" description="Create a competency group to start defining skills." />}
          {library.groups.length > 0 && visible.length === 0 && <EmptyState title="No matching groups or skills" description="Try another search or reset your filters." />}
          <div className="stack competency-group-list" aria-label="Competency groups">{visible.map(group => <Button key={group.id} variant="ghost" className="competency-group-choice" aria-pressed={group.id === groupId} onClick={() => { setSelectedId(group.id); setNotice('') }}><span>{group.name}{' '}<span className="competency-group-count">{group.skillCount} {group.skillCount === 1 ? 'skill' : 'skills'}</span>{group.status === 'ARCHIVED' && <Badge>Archived</Badge>}</span></Button>)}</div>
        </Card>
        <section className="stack" aria-label="Skills in selected competency group">
          {!selected ? <Card><EmptyState title="Select a competency group" description="Skills and assessment criteria will appear here." /></Card> : <>
            <Card headingLevel={2} title={selected.name} description={selected.description} actions={<Button disabled={selected.status === 'ARCHIVED'} onClick={() => setDialog({ type: 'skill', skill: null })}>+ Add Skill</Button>}>
              <div className="row"><Badge>{selected.status === 'ARCHIVED' ? 'Archived' : 'Active'}</Badge><span className="text-muted">{selected.skillCount} {selected.skillCount === 1 ? 'skill' : 'skills'}</span></div>
              <details><summary>Group Actions</summary><div className="row competency-actions">
                <Button variant="ghost" onClick={() => setDialog({ type: 'group', group: selected })}>Edit Group</Button>
                <Button variant="ghost" onClick={() => action('Duplicate', 'Group', selected)}>Duplicate Group</Button>
                <Button variant="ghost" onClick={() => action(selected.status === 'ARCHIVED' ? 'Restore' : 'Archive', 'Group', selected, selected.status === 'ARCHIVED' ? [] : [...new Set(members.flatMap(skill => usageById.get(skill.id)?.archiveBlockers ?? []))])}>{selected.status === 'ARCHIVED' ? 'Restore Group' : 'Archive Group'}</Button>
                <Button variant="ghost" onClick={() => action('Delete', 'Group', selected, members.length ? ['This group contains skills, including archived skills. Archive the group instead.'] : [])}>Delete Group</Button>
              </div></details>
              {selected.status === 'ARCHIVED' && <p className="text-muted">Restore this group before adding or restoring skills. Individually active skills are effectively archived here.</p>}
            </Card>
            {selected.visibleSkills.length === 0 && <Card><EmptyState title={members.length ? 'No matching skills' : 'No skills yet'} description={members.length ? 'Change your search or filters to see more skills.' : 'Add the first skill and define its assessment criteria.'} /></Card>}
            {selected.visibleSkills.map(skill => {
              const usage = usageById.get(skill.id)
              return <Card key={skill.id} title={skill.name} actions={<details><summary>Skill Actions</summary><div className="stack">
                <Button variant="ghost" disabled={skill.assessmentProtected} title={skill.assessmentProtected ? 'Assessment history protects this rubric. Duplicate the skill for changes.' : undefined} aria-label={`Edit ${skill.name}`} onClick={() => setDialog({ type: 'skill', skill })}>Edit</Button>
                <Button variant="ghost" aria-label={`Duplicate ${skill.name}`} disabled={selected.status === 'ARCHIVED'} onClick={() => action('Duplicate', 'Skill', skill)}>Duplicate Skill</Button>
                <Button variant="ghost" aria-label={`${skill.status === 'ARCHIVED' ? 'Restore' : 'Archive'} ${skill.name}`} onClick={() => action(skill.status === 'ARCHIVED' ? 'Restore' : 'Archive', 'Skill', skill, skill.status === 'ARCHIVED' ? selected.status === 'ARCHIVED' ? ['Restore the parent group first.'] : [] : usage?.archiveBlockers ?? [])}>{skill.status === 'ARCHIVED' ? 'Restore Skill' : 'Archive Skill'}</Button>
                <Button variant="ghost" aria-label={`Delete ${skill.name}`} onClick={() => setDialog({ type: 'delete', skill, blockers: usage?.deleteBlockers ?? [] })}>Delete</Button>
              </div></details>}>
                <div className="stack"><div className="row"><Badge>{effectiveActive(skill, selected) ? 'Active' : 'Archived'}</Badge><span>{skill.criteria.length} Criteria</span></div><p>Scoring scale: {skill.scoringScale === 'ONE_TO_FIVE' ? '1–5' : '0–100'}</p>
                  {skill.assessmentProtected && <><Badge>Linked to assessments · Read only</Badge><p className="text-muted">Assessment history protects this rubric. Duplicate the skill to create an independent definition.</p></>}
                  <details><summary>View Assessment Criteria ({skill.criteria.length})</summary><ol className="competency-criteria-list">{skill.criteria.map(criterion => <li key={criterion.id}><strong>{criterion.name}</strong>{criterion.description && <p className="text-muted">{criterion.description}</p>}{criterion.scoringGuide?.length > 0 && <dl className="competency-guide">{criterion.scoringGuide.map((band, index) => <div key={index}><dt><strong>{band.minimum === band.maximum ? band.minimum : `${band.minimum} to ${band.maximum}${index === criterion.scoringGuide.length - 1 ? ' inclusive' : ' exclusive'}`} · {band.level}</strong></dt><dd>{band.description}</dd></div>)}</dl>}</li>)}</ol></details>
                  <details><summary>Usage and Dependencies</summary>{usage ? <div className="stack"><p>Training Programs: {usage.trainingPrograms} · Active links: {usage.activeTrainingPrograms}</p><p>Assessments: {usage.assessments} · Practice Evidence: {usage.evidenceCount} · Pending: {usage.pendingEvidence}</p>{[...new Set([...usage.archiveBlockers, ...usage.deleteBlockers])].map(reason => <p className="text-muted" key={reason}>{reason}</p>)}{!usage.archiveBlockers.length && <p className="text-muted">No current dependency prevents archiving. The server checks again when saving.</p>}</div> : <p>Usage information is unavailable. Reload the library.</p>}</details>
                </div>
              </Card>
            })}
          </>}
        </section>
      </div>
    </>}
    {dialog?.type === 'group' && <GroupDialog group={dialog.group} onClose={() => setDialog(null)} onSave={saveGroup} />}
    {dialog?.type === 'skill' && <SkillDialog skill={dialog.skill} groupName={selected.name} onClose={() => setDialog(null)} onSave={saveSkill} />}
    {dialog?.type === 'delete' && <DeleteSkillDialog skill={dialog.skill} blockers={dialog.blockers} onClose={() => setDialog(null)} onDelete={async () => { await service.deleteSkill(dialog.skill); completed('Skill deleted successfully.') }} />}
    {dialog?.type === 'action' && <DefinitionActionDialog {...dialog} onClose={() => setDialog(null)} onSubmit={performAction} />}
  </div>
}
