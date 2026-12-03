import { EmptyState, PageHeader } from '../../components/ui/index.js'
import BackButton from '../../app/components/BackButton.jsx'
import { useAuth } from '../auth/useAuth.js'
import './training.css'

export default function TrainingDeferredPage({ editing = false }) {
  const { user } = useAuth(), role = user.activeRoles[0].toLowerCase()
  const to = `/workspace/${role}/training/${role === 'barista' ? 'assigned-programs' : 'programs'}`
  return <div className="stack stack-lg"><PageHeader title={editing ? 'Edit Training Program' : 'Training Tasks'} actions={<BackButton to={to} />} /><EmptyState title={editing ? 'Program editing is not available yet.' : 'Training tasks are not available yet.'} description="View your available training programs for current information." /></div>
}
