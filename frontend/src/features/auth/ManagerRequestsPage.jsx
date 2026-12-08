import { DateTime, Alert, Button, Card, Dialog, Input, LoadingSpinner, PageHeader, Select, Table } from '../../components/ui/index.js'
import { userIdentityLabel } from '../../components/userIdentityLabel.js'
import UserIdentity from '../../components/UserIdentity.jsx'
import { useCallback, useEffect, useRef, useState } from 'react'

import { useAuth } from './useAuth.js'
export default function ManagerRequestsPage() {
 const { request } = useAuth()
 const [result, setResult] = useState(null); const [busy, setBusy] = useState(false)
 const [message, setMessage] = useState(''); const [notice, setNotice] = useState('')
 const [reason, setReason] = useState(''); const [page, setPage] = useState(0); const [status, setStatus] = useState('PENDING')
 const [selected, setSelected] = useState(null); const [revision, setRevision] = useState(0)
 const [search, setSearch] = useState('')
 const pending = useRef(false); const cancel = useRef(null)
 const key = `${status}:${page}:${search}:${revision}`
 const load = useCallback(() => request(`/auth/manager-requests?page=${page}${status === 'PENDING' ? '' : `&status=${status}`}${search ? `&search=${encodeURIComponent(search)}` : ''}`), [request, page, status, search])
 useEffect(() => { let active = true; load().then(rows => { if (active) setResult({ key, rows }) }).catch(error => { if (active) setResult({ key, error: error.message }) }); return () => { active = false } }, [load, key])
 const current = result?.key === key ? result : null
 async function review(event) {
  event.preventDefault()
  if (pending.current || !reason.trim()) return
  pending.current = true; setBusy(true); setMessage(''); setNotice('')
  try {
   const result = await request(`/auth/manager-requests/${selected.row.id}/${selected.approved ? 'approve' : 'reject'}`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ reason: reason.trim() }) })
   setNotice(`Request ${result.status.toLowerCase()}. The user must sign in again.`)
   setReason(''); setSelected(null); setRevision(value => value + 1)
  } catch (error) { setMessage(error.message || 'The review could not be saved.') }
  finally { pending.current = false; setBusy(false) }
 }
 return <div className="stack stack-lg"><PageHeader title="Manager Role Requests" description="Review requests and inspect recorded decisions. Approval grants Manager access at the user's next sign-in." />
  {notice && <Alert tone="success">{notice}</Alert>}
  <Card title="Requests"><div className="stack"><Input label="Search applicants" placeholder="Full name or username" maxLength={254} value={search} disabled={busy} onChange={event => { setSearch(event.target.value); setPage(0) }} /><Select label="Request status" value={status} disabled={busy} onChange={event => { setStatus(event.target.value); setPage(0) }}>{[['PENDING', 'Pending requests'], ['PROCESSED', 'Request history'], ['APPROVED', 'Approved'], ['REJECTED', 'Rejected']].map(([value, label]) => <option key={value} value={value}>{label}</option>)}</Select></div></Card>
  {!current ? <LoadingSpinner label="Loading Manager requests" /> : current.error ? <Alert tone="error"><p>{current.error}</p><Button onClick={() => setRevision(value => value + 1)}>Retry Manager requests</Button></Alert> : <>
   {current.rows.length === 0 && <Card title={status === 'PENDING' ? 'No pending requests' : 'No processed requests'}><p>No requests on this page.</p></Card>}
   {status === 'PENDING' ? current.rows.map(row => <Card key={row.id} title={<UserIdentity user={row} />}><div className="stack"><p>Requested role: MANAGER · Requested: {<DateTime value={row.createdAt} withTime />} · {row.status}</p><div className="row"><Button aria-label={row.username ? `Approve ${userIdentityLabel(row)}` : undefined} disabled={busy} onClick={() => { setSelected({ row, approved: true }); setMessage(''); setReason('') }}>Approve {row.fullName}</Button><Button aria-label={row.username ? `Reject ${userIdentityLabel(row)}` : undefined} variant="danger" disabled={busy} onClick={() => { setSelected({ row, approved: false }); setMessage(''); setReason('') }}>Reject {row.fullName}</Button></div></div></Card>) : current.rows.length > 0 && <Card title="Request history"><Table caption="Processed Manager requests" rows={current.rows} columns={[
    { key: 'fullName', layout: 'identity', header: 'Applicant', rowHeader: true, render: row => <UserIdentity user={row} compact /> }, { key: 'status', layout: 'nowrap', header: 'Outcome' },
    { key: 'reviewerId', layout: 'identifier', header: 'Reviewer ID' }, { key: 'createdAt', layout: 'timestamp', header: 'Requested', render: row => <DateTime value={row.createdAt} withTime /> },
    { key: 'reviewedAt', layout: 'timestamp', header: 'Processed', render: row => <DateTime value={row.reviewedAt} withTime empty="Not recorded" /> },
    { key: 'reason', layout: 'text', header: 'Decision reason', render: row => row.reason || 'Not recorded' },
   ]} /></Card>}
   <div className="row"><Button variant="secondary" disabled={busy || page === 0} onClick={() => setPage(value => value - 1)}>Previous page</Button><Button variant="secondary" disabled={busy || current.rows.length < 50} onClick={() => setPage(value => value + 1)}>Next page</Button></div>
  </>}
  {selected && <Dialog open title={selected.approved ? 'Approve Manager request?' : 'Reject Manager request?'} initialFocusRef={cancel} onClose={() => { if (!pending.current) setSelected(null) }}><form onSubmit={review} className="stack"><UserIdentity user={selected.row} /><p>This user requested MANAGER access. The current account and request state will be validated before saving.</p><Input label="Decision reason" value={reason} onChange={event => setReason(event.target.value)} maxLength={500} required disabled={busy} />{message && <Alert tone="error">{message}</Alert>}<div className="row"><Button ref={cancel} variant="secondary" disabled={busy} onClick={() => setSelected(null)}>Cancel</Button><Button type="submit" variant={selected.approved ? 'primary' : 'danger'} loading={busy} disabled={!reason.trim()}>Confirm decision</Button></div></form></Dialog>}
 </div>
}
