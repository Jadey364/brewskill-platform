import { useEffect, useMemo, useState } from 'react'
import { Alert, Badge, Button, Card, EmptyState, LoadingSpinner, PageHeader } from '../../components/ui/index.js'
import { useAuth } from '../auth/useAuth.js'
import { createCompetencyService } from './service.js'
import GroupDialog from './GroupDialog.jsx'
import SkillDialog from './SkillDialog.jsx'
import DeleteSkillDialog from './DeleteSkillDialog.jsx'
import './competency.css'

export default function CompetencyModelsPage() {
  const { request } = useAuth()
  const service = useMemo(() => createCompetencyService(request), [request])
  const [groups, setGroups] = useState([])
  const [selectedId, setSelectedId] = useState(null)
  const [groupState, setGroupState] = useState({ loading: true, error: '' })
  const [skillState, setSkillState] = useState({ groupId: null, rows: [], loading: false, error: '' })
  const [revision, setRevision] = useState(0)
  const [dialog, setDialog] = useState(null)
  const [notice, setNotice] = useState('')
  const selected = groups.find(group => group.id === selectedId) ?? groups[0]
  const groupId = selected?.id

  useEffect(() => {
    let active = true
    service.listGroups().then(rows => { if (active) { setGroups(rows); setGroupState({ loading: false, error: '' }) } })
      .catch(error => { if (active) setGroupState({ loading: false, error: error.message }) })
    return () => { active = false }
  }, [service, revision])

  useEffect(() => {
    if (!groupId) return
    let active = true
    service.listSkills(groupId).then(rows => { if (active) setSkillState({ groupId, rows, loading: false, error: '' }) })
      .catch(error => { if (active) setSkillState({ groupId, rows: [], loading: false, error: error.message }) })
    return () => { active = false }
  }, [service, groupId, revision])

  function refresh() {
    setGroupState({ loading: true, error: '' })
    setSkillState({ groupId: null, rows: [], loading: true, error: '' })
    setRevision(current => current + 1)
  }
  function completed(message) { setDialog(null); setNotice(message); refresh() }
  async function saveGroup(input) {
    const saved = await service.saveGroup(dialog.group, input)
    setSelectedId(saved.id)
    completed(dialog.group ? 'Competency group updated successfully.' : 'Competency group added successfully.')
  }
  async function saveSkill(input) {
    await service.saveSkill(groupId, dialog.skill, input)
    completed(dialog.skill ? 'Skill updated successfully.' : 'Skill added successfully.')
  }
  async function deleteSkill() {
    await service.deleteSkill(dialog.skill)
    completed('Skill deleted successfully.')
  }
  const loadingSkills = groupId && (skillState.groupId !== groupId || skillState.loading)
  const rows = skillState.groupId === groupId ? skillState.rows : []
  return <div className="stack stack-lg">
    <PageHeader title="Competency Models" description="Manage skills and assessment criteria" actions={<Button onClick={() => { setNotice(''); setDialog({ type: 'group', group: null }) }}>+ New Competency Group</Button>} />
    {notice && <Alert tone="success" onDismiss={() => setNotice('')}>{notice}</Alert>}
    {groupState.error && <Alert tone="error"><div className="stack"><p>{groupState.error}</p><Button variant="secondary" onClick={refresh}>Retry loading models</Button></div></Alert>}
    <div className="competency-panels">
      <Card title="Competency Groups" headingLevel={2}>
        {groupState.loading && <LoadingSpinner label="Loading competency groups" />}
        {!groupState.loading && !groupState.error && groups.length === 0 && <EmptyState title="No competency groups" description="Create a competency group to start defining skills." />}
        <div className="stack competency-group-list" aria-label="Competency groups">
          {groups.map(group => <Button key={group.id} variant="ghost" className="competency-group-choice" aria-pressed={group.id === groupId} onClick={() => { setSelectedId(group.id); setNotice('') }}>
            <span>{group.name}{' '}<span className="competency-group-count">{group.skillCount} {group.skillCount === 1 ? 'skill' : 'skills'}</span></span>
          </Button>)}
        </div>
      </Card>
      <section className="stack" aria-label="Skills in selected competency group">
        {!selected ? <Card><EmptyState title="Select a competency group" description="Skills and assessment criteria will appear here." /></Card> : <>
          <Card headingLevel={2} title={selected.name} description={selected.description} actions={<Button onClick={() => setDialog({ type: 'skill', skill: null })}>+ Add Skill</Button>}>
            <div className="row"><span className="text-muted">{selected.skillCount} {selected.skillCount === 1 ? 'skill' : 'skills'}</span><Button variant="ghost" onClick={() => setDialog({ type: 'group', group: selected })}>Edit Group</Button></div>
          </Card>
          {loadingSkills ? <LoadingSpinner label="Loading skills" /> : skillState.error ? <Alert tone="error"><div className="stack"><p>{skillState.error}</p><Button variant="secondary" onClick={refresh}>Retry loading skills</Button></div></Alert> : <>
            {rows.length === 0 && <Card><EmptyState title="No skills yet" description="Add the first skill and define its assessment criteria." /></Card>}
            {rows.map(skill => <Card key={skill.id} title={skill.name} actions={<div className="row"><Button variant="ghost" disabled={skill.assessmentProtected} aria-label={`Edit ${skill.name}`} onClick={() => setDialog({ type: 'skill', skill })}>Edit</Button><Button variant="ghost" aria-label={`Delete ${skill.name}`} onClick={() => setDialog({ type: 'delete', skill })}>Delete</Button></div>}>
              <div className="stack">
                <p>Scoring scale: {skill.scoringScale === 'ONE_TO_FIVE' ? '1–5' : '0–100'}</p>
                {skill.assessmentProtected && <Badge>Linked to assessments · Read only</Badge>}
                <details><summary>View Assessment Criteria ({skill.criteria.length})</summary><ol className="competency-criteria-list">{skill.criteria.map(criterion => <li key={criterion.id}><strong>{criterion.name}</strong>{criterion.description && <p className="text-muted">{criterion.description}</p>}</li>)}</ol></details>
              </div>
            </Card>)}
          </>}
        </>}
      </section>
    </div>
    {dialog?.type === 'group' && <GroupDialog group={dialog.group} onClose={() => setDialog(null)} onSave={saveGroup} />}
    {dialog?.type === 'skill' && <SkillDialog skill={dialog.skill} groupName={selected.name} onClose={() => setDialog(null)} onSave={saveSkill} />}
    {dialog?.type === 'delete' && <DeleteSkillDialog skill={dialog.skill} onClose={() => setDialog(null)} onDelete={deleteSkill} />}
  </div>
}

