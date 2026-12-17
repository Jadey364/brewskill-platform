import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button, Card, DateTime, Input, PageHeader, Select, Table } from '../../components/ui/index.js'
import { useAuth } from '../auth/useAuth.js'
import { useTrainingRead, useTrainingService } from './useTrainingRead.js'
import { ReadState } from './TrainingReadComponents.jsx'
import LearningResourceEditor from './LearningResourceEditor.jsx'
import { LearningStatus } from './LearningShared.jsx'
import { libraryPath, readable } from './learningFormat.js'
import { useLearningAction, useLearningService } from './learningService.js'
import PracticalMediaLibrary from './PracticalMediaLibrary.jsx'

const statuses = ['DRAFT', 'TRAINER_REVIEW', 'MANAGER_APPROVAL', 'REVISION_REQUESTED', 'REJECTED', 'APPROVED', 'PUBLISHED']

export default function LearningLibraryPage() {
  const { user } = useAuth()
  const role = user.activeRoles[0]
  const base = libraryPath(role)
  const service = useLearningService()
  const dictionary = useTrainingRead(useTrainingService(), 'dictionary', [])
  const action = useLearningAction()
  const navigate = useNavigate()
  const [creating, setCreating] = useState(false)
  const [filters, setFilters] = useState({ search: '', category: '', status: '', skill: '', page: 0 })
  const read = useTrainingRead(service, 'library', [filters])
  const change = key => event => setFilters(current => ({ ...current, page: 0, [key]: event.target.value }))
  const columns = [
    { key: 'name', header: 'Resource', rowHeader: true, render: item => <Button variant="ghost" to={`${base}/${item.id}`}>{item.metadata.name}</Button> },
    { key: 'category', header: 'Category', render: item => item.metadata.category },
    { key: 'status', header: 'Status', render: item => <LearningStatus value={item.status} /> },
    { key: 'latestVersion', header: 'Latest visible version', layout: 'number' },
    { key: 'latestApprovedVersion', header: 'Latest approved', layout: 'number', render: item => item.latestApprovedVersion ?? '—' },
    { key: 'createdAt', header: 'Created', layout: 'timestamp', render: item => <DateTime value={item.createdAt} /> },
  ]
  return <div className="stack stack-lg">
    <PageHeader title="Learning Resource Library" description="Create and review PDF-based lessons, videos and reusable practice questions."
      actions={!creating && <Button onClick={() => setCreating(true)}>Create resource</Button>} />
    {creating ? <LearningResourceEditor manager={role === 'MANAGER'} action={action} onCancel={() => setCreating(false)}
      onSave={(details, source) => action.run(() => service.create(details, source), view => navigate(`${base}/${view.resource.id}`))} /> : <>
      <Card title="Find resources"><div className="learning-filter">
        <Input label="Search resources" value={filters.search} onChange={change('search')} maxLength={254} />
        <Input label="Category" value={filters.category} onChange={change('category')} maxLength={80} />
        <Select label="Status" value={filters.status} onChange={change('status')}><option value="">All statuses</option>
          {statuses.map(status => <option key={status} value={status}>{readable(status)}</option>)}
        </Select>
        <Select label="Competency skill" value={filters.skill} onChange={change('skill')}><option value="">All skills</option>
          {(dictionary.data ?? []).map(group => <optgroup key={group.id} label={group.name}>{group.skills.map(skill =>
            <option key={skill.id} value={skill.id}>{skill.name}</option>)}</optgroup>)}
        </Select>
      </div></Card>
      <ReadState read={read} label="Loading learning resources">
        <Table caption="Learning resources" rows={read.data ?? []} columns={columns} emptyMessage="No matching resources." />
        <div className="row">
          <Button variant="secondary" disabled={filters.page === 0} onClick={() => setFilters(current => ({ ...current, page: current.page - 1 }))}>Previous page</Button>
          <span>Page {filters.page + 1}</span>
          <Button variant="secondary" disabled={(read.data?.length ?? 0) < 30} onClick={() => setFilters(current => ({ ...current, page: current.page + 1 }))}>Next page</Button>
        </div>
      </ReadState>
      <PracticalMediaLibrary service={service} groups={dictionary.data ?? []} manager={role === 'MANAGER'} userId={user.userId} />
    </>}
  </div>
}
