import { useCallback, useEffect, useState } from 'react'
import { Alert, Button, Card, Input, PageHeader } from '../../components/ui/index.js'
import { useAuth } from './useAuth.js'
export default function ManagerRequestsPage() {
 const { request } = useAuth()
 const [rows, setRows] = useState([]); const [busy, setBusy] = useState(false)
 const [message, setMessage] = useState(''); const [notice, setNotice] = useState('')
 const [reason, setReason] = useState(''); const [page, setPage] = useState(0)
 const load = useCallback(() => request(`/auth/manager-requests?page=${page}`), [request, page])
 useEffect(() => { let active = true; load().then(result => { if (active) setRows(result) }).catch(error => { if (active) setMessage(error.message) }); return () => { active = false } }, [load])
 async function review(id, approved) {
  if (busy) return
  setBusy(true); setMessage(''); setNotice('')
  try {
   const result = await request(`/auth/manager-requests/${id}/${approved ? 'approve' : 'reject'}`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(approved ? {} : { reason: reason || null }) })
   setNotice(`Request ${result.status.toLowerCase()}. The user must sign in again.`)
   setReason(''); setRows(await load())
  } catch (error) { setMessage(error.message || 'The review could not be saved.') }
  finally { setBusy(false) }
 }
 return <><PageHeader title="Manager Role Requests" description="Review pending requests. Approval grants Manager access at the user's next sign-in." />
  {message && <Alert tone="error">{message}</Alert>}{notice && <Alert tone="success">{notice}</Alert>}
  <Card title="Review details"><Input label="Optional rejection reason" value={reason} onChange={event => setReason(event.target.value)} maxLength={500} disabled={busy} /></Card>
  {rows.length === 0 && <Card title="No pending requests"><p>No requests are waiting on this page.</p></Card>}
  {rows.map(row => <Card key={row.id} title={row.fullName} description={[row.username, row.email].filter(Boolean).join(' · ')}><div className="stack"><p>Requested: {new Date(row.createdAt).toLocaleString()} · {row.status}</p><div className="row"><Button disabled={busy} onClick={() => review(row.id, true)}>Approve {row.fullName}</Button><Button variant="danger" disabled={busy} onClick={() => review(row.id, false)}>Reject {row.fullName}</Button></div></div></Card>)}
  <div className="row"><Button variant="secondary" disabled={busy || page === 0} onClick={() => setPage(current => current - 1)}>Previous page</Button><Button variant="secondary" disabled={busy || rows.length < 50} onClick={() => setPage(current => current + 1)}>Next page</Button></div>
 </>
}
