import { DateTime, Alert, Button, Card, EmptyState, Input, LoadingSpinner, PageHeader, Select, Table } from '../../components/ui/index.js'
import UserIdentity from '../../components/UserIdentity.jsx'
import { useEffect, useState } from 'react'

import { useAuth } from '../auth/useAuth.js'
const actions = ['LOCK', 'UNLOCK', 'DEACTIVATE', 'REACTIVATE', 'CHANGE_ROLE', 'APPROVE_MANAGER', 'REJECT_MANAGER']
export default function AuditLogsPage({ targetId }) {
  const { request } = useAuth()
  const [query, setQuery] = useState({ page: 0, size: 50, ...(targetId ? { target: targetId } : {}) })
  const [revision, setRevision] = useState(0)
  const [result, setResult] = useState(null)
  const key = JSON.stringify(query) + revision
  useEffect(() => {
    let active = true
    request(`/users/audit-logs?${new URLSearchParams(query)}`, { cache: 'no-store' }).then(data => { if (active) setResult({ key, data }) }).catch(error => { if (active) setResult({ key, error: error.message }) })
    return () => { active = false }
  }, [request, query, key])
  const current = result?.key === key ? result : null
  function apply(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const next = { page: 0, size: 50, ...(targetId ? { target: targetId } : {}) }
    for (const name of ['search', 'action', 'actor', 'target', 'from', 'to']) {
      const value = form.get(name)?.trim()
      if (value) next[name] = ['from', 'to'].includes(name) ? new Date(value).toISOString() : value
    }
    setQuery(next)
  }
  return <div className="stack stack-lg">
    {!targetId && <PageHeader title="Audit Logs" description="Read-only administrative activity and decision history." />}
    <Card title={targetId ? 'Administrative activity' : 'Administrative audit log'}>
      <div className="stack">
        <form onSubmit={apply} className="users-filters">
          <Input name="search" label="Search audit log" maxLength={254} placeholder="Actor, target or reason" />
          <Select name="action" label="Administrative action"><option value="">All actions</option>{actions.map(value => <option key={value}>{value}</option>)}</Select>
          <Input name="actor" label="Actor ID" type="number" min="1" />
          {!targetId && <Input name="target" label="Target ID" type="number" min="1" />}
          <Input name="from" label="From time" type="datetime-local" />
          <Input name="to" label="To time" type="datetime-local" />
          <div className="row"><Button type="submit">Filter audit log</Button><Button type="reset" variant="secondary" onClick={() => setQuery({ page: 0, size: 50, ...(targetId ? { target: targetId } : {}) })}>Reset audit filters</Button></div>
        </form>
        {!current ? <LoadingSpinner label="Loading administrative activity" /> : current.error ? <Alert tone="error"><p>{current.error}</p><Button variant="secondary" onClick={() => setRevision(value => value + 1)}>Retry audit log</Button></Alert> : <>
          {current.data.items.length === 0 ? <EmptyState title="No recorded administrative activity" description="Historical actions before audit recording are unavailable." /> : <Table caption="Administrative activity" rows={current.data.items} columns={[
            { key: 'action', layout: 'actions', header: 'Action', rowHeader: true },
            { key: 'actorName', layout: 'identity', header: 'Actor', render: row => <UserIdentity user={{ fullName: row.actorName, username: row.actorUsername }} compact /> },
            { key: 'targetName', layout: 'identity', header: 'Target', render: row => <UserIdentity user={{ fullName: row.targetName, username: row.targetUsername }} compact /> },
            { key: 'occurredAt', layout: 'timestamp', header: 'Time', render: row => <DateTime value={row.occurredAt} withTime /> },
            { key: 'reason', layout: 'text', header: 'Reason' },
            { key: 'change', layout: 'text', header: 'Before / After', render: row => `${row.beforeValue ?? 'Not recorded'} / ${row.afterValue ?? 'Not recorded'}` },
          ]} />}
          <div className="row users-pagination"><p>{current.data.totalElements} records</p><Button variant="secondary" disabled={query.page === 0} onClick={() => setQuery(value => ({ ...value, page: value.page - 1 }))}>Previous audit page</Button><Button variant="secondary" disabled={query.page + 1 >= current.data.totalPages} onClick={() => setQuery(value => ({ ...value, page: value.page + 1 }))}>Next audit page</Button></div>
        </>}
      </div>
    </Card>
  </div>
}
