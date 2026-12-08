import { DateTime, Alert, Button, Dialog, EmptyState } from '../../components/ui/index.js'
import { useState } from 'react'

import { useTrainingRead } from './useTrainingRead.js'
import { Pagination, ReadState } from './TrainingReadComponents.jsx'
import { formatAssignmentTime } from './trainingFormatting.js'
const titles = { ASSIGNED: 'New Program Assignment', PUBLISHED: 'Program Published', DEADLINE_UPDATED: 'Deadline Updated', COMPLETED: 'Program Completed', CANCELLED: 'Program Cancelled', TRAINER_REASSIGNED: 'Trainer Reassigned' }
export default function TrainingNotifications({ service, onClose }) {
  const [page, setPage] = useState(0)
  const read = useTrainingRead(service, 'notices', [{ page, size: 10 }])
  return <Dialog open title="Training Notifications" onClose={onClose} footer={<Button onClick={onClose}>Close Notifications</Button>}><ReadState read={read} label="Loading training notifications">{read.data && <div className="stack">{read.data.items.length === 0 && <EmptyState title="No training notifications" description="Program assignment and lifecycle updates will appear here." />}{read.data.items.map(notice => <section className="stack" key={notice.id}><h3>{titles[notice.eventType] ?? 'Training Update'}</h3><p>{notice.programName}</p><p>Target completion date: <DateTime value={notice.targetDate} /></p><time dateTime={notice.assignedAt}>{formatAssignmentTime(notice.assignedAt)}</time>{notice.assignmentActive ? <Button variant="secondary" to={`/workspace/barista/training/assigned-programs/${notice.programId}`} onClick={onClose}>View Program</Button> : <Alert tone="neutral">This assignment is no longer accessible. The notification is kept as history.</Alert>}</section>)}<Pagination data={read.data} page={page} onPage={setPage} label="notifications" /></div>}</ReadState></Dialog>
}
