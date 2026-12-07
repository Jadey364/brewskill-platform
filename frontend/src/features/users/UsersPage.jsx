import { useEffect, useMemo, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { Alert, Badge, Button, Card, EmptyState, Input, LoadingSpinner, PageHeader, Select, Table } from '../../components/ui/index.js'
import { useAuth } from '../auth/useAuth.js'
import UserAvatar from '../auth/UserAvatar.jsx'
import { createUserService } from './service.js'
import './users.css'

export default function UsersPage() {
  const { request } = useAuth()
  const service = useMemo(() => createUserService(request), [request])
  const [params, setParams] = useSearchParams()
  const search = params.get('search') ?? ''; const role = params.get('role') ?? ''; const status = params.get('status') ?? ''
  const sort = params.get('sort') ?? 'id:asc'
  const rawPage = Number(params.get('page') ?? 0)
  const page = Number.isSafeInteger(rawPage) && rawPage >= 0 ? rawPage : 0
  const query = useMemo(() => ({ page, size: 50, search, role, status, ...(sort !== 'id:asc' ? { sort } : {}) }), [page, search, role, status, sort])
  const [revision, setRevision] = useState(0)
  const key = `${JSON.stringify(query)}:${revision}`
  const [result, setResult] = useState(null)
  useEffect(() => {
    let active = true
    Promise.all([service.directory(query), service.statistics()])
      .then(([directory, statistics]) => { if (active) setResult({ key, directory, statistics }) })
      .catch(error => { if (active) setResult({ key, error: error.message }) })
    return () => { active = false }
  }, [service, query, key])
  const current = result?.key === key ? result : null
  const filtered = Boolean(search || role || status)
  function apply(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const next = new URLSearchParams()
    for (const name of ['search', 'role', 'status', 'sort']) {
      const value = form.get(name).trim()
      if (value && !(name === 'sort' && value === 'id:asc')) next.set(name, value)
    }
    setParams(next)
    setRevision(value => value + 1)
  }
  function changePage(next) { const updated = new URLSearchParams(params); updated.set('page', next); setParams(updated) }
  return <div className="stack stack-lg">
    <PageHeader title="User Management" description="Manage users and account access." />
    {!current ? <LoadingSpinner label="Loading user directory" /> : current.error ? <Alert tone="error"><div className="stack"><p>{current.error}</p><Button variant="secondary" onClick={() => setRevision(value => value + 1)}>Retry loading users</Button></div></Alert> : <div className="grid-three">
      {[['Total Users', current.statistics.totalUsers], ['Active Users', current.statistics.activeUsers], ['Locked Users', current.statistics.lockedUsers]].map(([title, value]) => <Card key={title} title={title}><p className="users-stat">{value.toLocaleString()}</p></Card>)}
    </div>}
    {current?.statistics && <Card title="Account breakdown"><div className="row"><span>Inactive: {current.statistics.inactiveUsers ?? 0}</span>{Object.entries(current.statistics.usersByRole ?? {}).map(([role, count]) => <span key={role}>{role}: {count}</span>)}</div></Card>}
    <Card title="All Users" headingLevel={2}>
      <div className="stack">
        <form key={`${search}:${role}:${status}:${sort}:${revision}`} onSubmit={apply} className="users-filters">
          <Input label="Search users" name="search" defaultValue={search} maxLength={254} placeholder="Name, username or email" />
          <Select label="Role" name="role" defaultValue={role}><option value="">All roles</option>{['ADMIN', 'BARISTA', 'TRAINER', 'MANAGER'].map(value => <option key={value}>{value}</option>)}</Select>
          <Select label="Account status" name="status" defaultValue={status}><option value="">All statuses</option>{['ACTIVE', 'LOCKED', 'INACTIVE'].map(value => <option key={value}>{value}</option>)}</Select>
          <Select label="Sort users" name="sort" defaultValue={sort}>{[['id:asc', 'Registration order'], ['fullName:asc', 'Name A-Z'], ['fullName:desc', 'Name Z-A'], ['username:asc', 'Username A-Z'], ['createdAt:desc', 'Newest registered'], ['createdAt:asc', 'Oldest registered']].map(([value, label]) => <option key={value} value={value}>{label}</option>)}</Select>
          <div className="row"><Button type="submit">Apply filters</Button><Button variant="secondary" onClick={() => { setParams({}); setRevision(value => value + 1) }}>Reset filters</Button></div>
        </form>
        {current && !current.error && <>
          {current.directory.items.length === 0 ? <EmptyState title={filtered ? 'No matching users' : page > 0 ? 'No users on this page' : 'No registered users'} description={filtered ? 'Try another search or reset the filters.' : page > 0 ? 'Return to an earlier page to view users.' : 'Registered accounts will appear here.'} /> : <Table caption="User directory" rows={current.directory.items} columns={[
            { key: 'user', header: 'User', rowHeader: true, render: account => <div className="users-identity"><UserAvatar user={{ fullName: account.fullName, username: account.username }} /><span><strong>{account.fullName}</strong><span className="users-secondary">{account.username || 'Username not provided'}</span><span className="users-secondary">{account.email || 'Email not provided'}</span></span></div> },
            { key: 'role', header: 'Role', render: account => <Badge>{account.role || 'Not assigned'}</Badge> },
            { key: 'status', header: 'Status', render: account => <Badge tone={account.status === 'ACTIVE' ? 'success' : account.status === 'LOCKED' ? 'error' : 'neutral'}>{account.status}</Badge> },
            { key: 'authentication', header: 'Authentication', render: account => account.signInMethods?.join(', ') || 'Not recorded' },
            { key: 'createdAt', header: 'Registered', render: account => account.createdAt ? new Date(account.createdAt).toLocaleDateString() : 'Not recorded' },
            { key: 'lastLoginAt', header: 'Last login', render: account => account.lastLoginAt ? new Date(account.lastLoginAt).toLocaleString() : 'Not recorded' },
            { key: 'actions', header: 'Actions', render: account => <Button variant="ghost" to={`/workspace/admin/users/${account.id}?${params}`} aria-label={`View ${account.fullName}`}>View details</Button> },
          ]} />}
          <div className="row users-pagination" aria-label="User directory pagination"><p>{current.directory.totalElements} users · Page {page + 1} of {Math.max(1, current.directory.totalPages)}</p><div className="row"><Button variant="secondary" disabled={page === 0} onClick={() => changePage(page - 1)}>Previous page</Button><Button variant="secondary" disabled={page + 1 >= current.directory.totalPages} onClick={() => changePage(page + 1)}>Next page</Button></div></div>
        </>}
      </div>
    </Card>
  </div>
}
